package com.ruoyi.inspection.service;

import com.alibaba.fastjson2.JSON;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.security.utils.LoginHelper;
import com.ruoyi.inspection.domain.InspectionCycle;
import com.ruoyi.inspection.domain.InspectionRoute;
import com.ruoyi.inspection.domain.InspectionTask;
import com.ruoyi.inspection.domain.bo.TaskGenerationBo;
import com.ruoyi.inspection.domain.vo.GenerationLog;
import com.ruoyi.inspection.domain.vo.RouteLockStatusVo;
import com.ruoyi.inspection.domain.vo.TaskGenerationProgressVo;
import com.ruoyi.inspection.mapper.InspectionCycleMapper;
import com.ruoyi.inspection.mapper.InspectionRouteMapper;
import com.ruoyi.inspection.mapper.InspectionTaskMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 任务生成服务
 *
 * @author James (Developer Agent)
 * @date 2025-11-21
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TaskGenerationService {

    private final InspectionTaskMapper taskMapper;
    private final InspectionRouteMapper routeMapper;
    private final InspectionCycleMapper cycleMapper;
    private final CycleMatchService cycleMatchService;
    private final IRouteLockService routeLockService;

    // 进度存储Map（线程安全）
    private final Map<String, TaskGenerationProgress> progressMap = new ConcurrentHashMap<>();

    /**
     * 初始化进度记录
     */
    public void initProgress(String taskId) {
        TaskGenerationProgress progress = new TaskGenerationProgress();
        progress.setTaskId(taskId);
        progress.setStatus("PENDING");
        progress.setCurrentStep("准备中...");
        // 在同步方法中保存租户ID和用户ID，用于异步任务中使用
        progress.setTenantId(LoginHelper.getTenantId());
        progress.setUserId(LoginHelper.getUserId());
        progressMap.put(taskId, progress);
        log.info("初始化任务生成进度: taskId={}, tenantId={}, userId={}", taskId, progress.getTenantId(), progress.getUserId());
    }

    /**
     * 执行任务生成
     */
    public void generateTasks(String taskId, TaskGenerationBo bo) {
        TaskGenerationProgress progress = progressMap.get(taskId);
        if (progress == null) {
            throw new ServiceException("进度记录不存在: " + taskId);
        }

        try {
            progress.setStatus("IN_PROGRESS");
            progress.setStartTime(System.currentTimeMillis());
            progressMap.put(taskId, progress);

            log.info("开始生成任务: taskId={}, startDate={}, endDate={}, deptId={}, routeCount={}",
                    taskId, bo.getStartDate(), bo.getEndDate(), bo.getDeptId(), bo.getRouteIds().size());

            // 1. 批量查询路线及其周期配置
            List<InspectionRoute> routes = new ArrayList<>();
            for (Long routeId : bo.getRouteIds()) {
                InspectionRoute route = routeMapper.selectOneById(routeId);
                if (route != null) {
                    routes.add(route);
                }
            }
            if (routes.isEmpty()) {
                throw new ServiceException("未找到选中的路线");
            }

            // 查询每个路线的周期
            Map<Long, InspectionCycle> cycleMap = new HashMap<>();
            for (InspectionRoute route : routes) {
                if (route.getCycleId() == null) {
                    log.warn("路线未关联周期，跳过: routeId={}", route.getRouteId());
                    continue;
                }
                InspectionCycle cycle = cycleMapper.selectOneById(route.getCycleId());
                if (cycle == null || cycle.getIsEnabled() == 0) {
                    log.warn("周期无效或禁用，跳过: cycleId={}", route.getCycleId());
                    continue;
                }
                cycleMap.put(route.getRouteId(), cycle);
            }

            // 2. 计算需要生成的任务
            List<TaskToGenerate> tasksToGenerate = calculateTasksToGenerate(routes, cycleMap, bo.getStartDate(), bo.getEndDate());
            progress.setTotalCount(tasksToGenerate.size());

            // 3. 批量检查已存在任务
            Set<String> existingKeys = loadExistingTaskKeys(bo.getRouteIds(), bo.getStartDate(), bo.getEndDate());
            progress.setExistingCount(existingKeys.size());

            // 4. 过滤或删除已存在的任务
            if (!bo.getOverwrite()) {
                // 不覆盖模式：过滤已存在的任务
                tasksToGenerate.removeIf(task -> {
                    String key = task.getRouteId() + "_" + task.getTaskDate();
                    if (existingKeys.contains(key)) {
                        progress.incrementSkipCount();
                        progress.addLog("WARN", task.getRouteName(), task.getTaskDate().toString(), "任务已存在，跳过");
                        return true;
                    }
                    return false;
                });
            } else {
                // 覆盖模式：删除已存在的任务
                if (!existingKeys.isEmpty()) {
                    int deletedCount = taskMapper.batchDeleteByKeys(new ArrayList<>(existingKeys));
                    progress.setOverwriteCount(deletedCount);
                    progress.addLog("INFO", "", "", "已删除" + deletedCount + "个已存在任务，将重新生成");
                }
            }

            // 5. 批量生成任务（每批100条）
            List<List<TaskToGenerate>> batches = partitionList(tasksToGenerate, 100);
            for (List<TaskToGenerate> batch : batches) {
                batchGenerateTasks(batch, progress);
            }

            // 6. 标记完成
            progress.setStatus("COMPLETED");
            progress.setEndTime(System.currentTimeMillis());
            log.info("任务生成完成: taskId={}, successCount={}, skipCount={}, failCount={}",
                    taskId, progress.getSuccessCount(), progress.getSkipCount(), progress.getFailCount());

        } catch (Exception e) {
            log.error("任务生成失败: taskId=" + taskId, e);
            progress.setStatus("FAILED");
            progress.setErrorMessage(e.getMessage());
        }
    }

    /**
     * 计算需要生成的任务
     */
    private List<TaskToGenerate> calculateTasksToGenerate(List<InspectionRoute> routes,
                                                          Map<Long, InspectionCycle> cycleMap,
                                                          LocalDate startDate,
                                                          LocalDate endDate) {
        List<TaskToGenerate> tasks = new ArrayList<>();

        for (InspectionRoute route : routes) {
            InspectionCycle cycle = cycleMap.get(route.getRouteId());
            if (cycle == null) {
                continue;
            }

            String routeName = route.getRouteName();

            // 遍历日期范围
            long daysBetween = startDate.datesUntil(endDate.plusDays(1)).count();
            Stream<LocalDate> dateStream = daysBetween > 50
                    ? startDate.datesUntil(endDate.plusDays(1)).parallel()
                    : startDate.datesUntil(endDate.plusDays(1));

            List<TaskToGenerate> routeTasks = dateStream
                    .filter(date -> cycleMatchService.matchCycleRule(cycle, date))
                    .map(date -> {
                        TaskToGenerate task = new TaskToGenerate();
                        task.setRouteId(route.getRouteId());
                        task.setRouteName(routeName);
                        task.setDeptId(route.getDeptId());
                        task.setCycleId(cycle.getCycleId());
                        task.setPeriodId(route.getPeriodId());
                        task.setTaskDate(date);
                        return task;
                    })
                    .collect(Collectors.toList());

            tasks.addAll(routeTasks);
        }

        return tasks;
    }

    /**
     * 批量检查已存在任务
     */
    private Set<String> loadExistingTaskKeys(List<Long> routeIds, LocalDate startDate, LocalDate endDate) {
        List<String> keys = taskMapper.selectExistingTaskKeys(routeIds, startDate, endDate);
        return new HashSet<>(keys);
    }

    /**
     * 批量生成任务
     */
    private void batchGenerateTasks(List<TaskToGenerate> batch, TaskGenerationProgress progress) {
        // 构建任务实体列表
        List<InspectionTask> taskEntities = new ArrayList<>();
        for (TaskToGenerate task : batch) {
            try {
                // 构建任务实体（传递progress以获取租户ID和用户ID）
                InspectionTask taskEntity = buildTaskEntity(task, progress);
                taskEntities.add(taskEntity);
            } catch (Exception e) {
                // 处理异常
                log.error("任务生成失败: routeId={}, date={}", task.getRouteId(), task.getTaskDate(), e);
                progress.incrementFailCount();
                progress.addLog("ERROR", task.getRouteName(), task.getTaskDate().toString(),
                        "任务生成失败: " + e.getMessage());

                progress.incrementProcessedCount();
                progress.updatePercentage();
            }
        }

        // 批量插入任务
        if (!taskEntities.isEmpty()) {
            try {
                taskMapper.batchInsertTasks(taskEntities);

                // 锁定路线（调用Story 3.3的服务）
                for (InspectionTask entity : taskEntities) {
                    RouteLockStatusVo lockStatus = routeLockService.getRouteLockStatus(entity.getRouteId());
                    boolean locked = routeLockService.lockRoute(entity.getRouteId(), entity.getTaskId());
                    if (!locked) {
                        log.warn("路线锁定失败（版本冲突），routeId={}", entity.getRouteId());
                    }
                }

                // 更新进度
                for (TaskToGenerate task : batch) {
                    progress.incrementSuccessCount();
                    progress.addLog("INFO", task.getRouteName(), task.getTaskDate().toString(), "任务生成成功");
                }

            } catch (Exception e) {
                // 处理异常
                log.error("批量任务生成失败", e);
                for (int i = 0; i < taskEntities.size(); i++) {
                    progress.incrementFailCount();
                }
                progress.addLog("ERROR", "", "", "批量任务生成失败: " + e.getMessage());
            }
        }
    }

    /**
     * 构建任务实体
     */
    private InspectionTask buildTaskEntity(TaskToGenerate task, TaskGenerationProgress progress) {
        InspectionTask entity = new InspectionTask();

        // 查询路线和周期信息
        InspectionRoute route = routeMapper.selectOneById(task.getRouteId());
        InspectionCycle cycle = cycleMapper.selectOneById(task.getCycleId());

        // 基本信息（使用progress中保存的租户ID和用户ID，避免异步线程中无法获取上下文）
        entity.setTenantId(progress.getTenantId());
        entity.setDeptId(route.getDeptId());
        entity.setRouteId(task.getRouteId());
        entity.setCycleId(task.getCycleId());
        entity.setPeriodId(task.getPeriodId());
        entity.setTaskDate(task.getTaskDate());
        entity.setStatus("NOT_STARTED");
        entity.setVersion(1);

        // 构建周期快照
        Map<String, Object> cycleSnapshot = new HashMap<>();
        cycleSnapshot.put("cycleType", cycle.getCycleType());
        cycleSnapshot.put("configJson", cycle.getConfigJson());
        cycleSnapshot.put("cycleName", cycle.getCycleName());
        cycleSnapshot.put("effectiveDate", cycle.getEffectiveDate());
        cycleSnapshot.put("expiryDate", cycle.getExpiryDate());
        entity.setCycleSnapshot(JSON.toJSONString(cycleSnapshot));

        // 构建时段快照
        Map<String, Object> periodSnapshot = new HashMap<>();
        periodSnapshot.put("periodName", ""); // 需要查询period名称
        periodSnapshot.put("periodInfoJson", "{}"); // 需要查询period配置
        entity.setPeriodSnapshot(JSON.toJSONString(periodSnapshot));

        // 审计字段（使用progress中保存的用户ID）
        entity.setCreateBy(progress.getUserId());
        entity.setCreateTime(new Date());

        return entity;
    }

    /**
     * 分批处理
     */
    private <T> List<List<T>> partitionList(List<T> list, int size) {
        List<List<T>> result = new ArrayList<>();
        for (int i = 0; i < list.size(); i += size) {
            int end = Math.min(i + size, list.size());
            result.add(list.subList(i, end));
        }
        return result;
    }

    /**
     * 获取生成进度
     */
    public TaskGenerationProgressVo getProgress(String taskId) {
        TaskGenerationProgress progress = progressMap.get(taskId);
        if (progress == null) {
            throw new ServiceException("进度记录不存在: " + taskId);
        }

        TaskGenerationProgressVo vo = new TaskGenerationProgressVo();
        vo.setTaskId(taskId);
        vo.setStatus(progress.getStatus());
        vo.setPercentage(progress.getPercentage());
        vo.setCurrentStep(progress.getCurrentStep());
        vo.setProcessedCount(progress.getProcessedCount());
        vo.setTotalCount(progress.getTotalCount());
        vo.setSuccessCount(progress.getSuccessCount());
        vo.setSkipCount(progress.getSkipCount());
        vo.setFailCount(progress.getFailCount());
        vo.setOverwriteCount(progress.getOverwriteCount());
        vo.setElapsedTimeMs(progress.getElapsedTimeMs());
        vo.setEstimatedRemainingMs(progress.getEstimatedRemainingMs());
        vo.setLogs(progress.getLogs());
        vo.setErrorMessage(progress.getErrorMessage());

        return vo;
    }

    /**
     * 取消任务生成
     */
    public void cancelGeneration(String taskId) {
        TaskGenerationProgress progress = progressMap.get(taskId);
        if (progress != null && "IN_PROGRESS".equals(progress.getStatus())) {
            progress.setStatus("CANCELLED");
            log.info("任务生成已取消: taskId={}", taskId);
        }
    }

    // 内部类：待生成的任务
    private static class TaskToGenerate {
        private Long routeId;
        private String routeName;
        private Long deptId;
        private Long cycleId;
        private Long periodId;
        private LocalDate taskDate;

        // getter/setter
        public Long getRouteId() { return routeId; }
        public void setRouteId(Long routeId) { this.routeId = routeId; }

        public String getRouteName() { return routeName; }
        public void setRouteName(String routeName) { this.routeName = routeName; }

        public Long getDeptId() { return deptId; }
        public void setDeptId(Long deptId) { this.deptId = deptId; }

        public Long getCycleId() { return cycleId; }
        public void setCycleId(Long cycleId) { this.cycleId = cycleId; }

        public Long getPeriodId() { return periodId; }
        public void setPeriodId(Long periodId) { this.periodId = periodId; }

        public LocalDate getTaskDate() { return taskDate; }
        public void setTaskDate(LocalDate taskDate) { this.taskDate = taskDate; }
    }

    // 内部类：生成进度
    private static class TaskGenerationProgress {
        private String taskId;
        private Long tenantId;    // 租户ID，从同步方法中保存（Long类型）
        private Long userId;      // 用户ID，从同步方法中保存
        private String status = "PENDING";
        private Integer percentage = 0;
        private String currentStep = "准备中...";
        private Integer totalCount = 0;
        private Integer processedCount = 0;
        private Integer successCount = 0;
        private Integer skipCount = 0;
        private Integer failCount = 0;
        private Integer overwriteCount = 0;
        private Integer existingCount = 0;
        private Long startTime;
        private Long endTime;
        private String errorMessage;
        private List<GenerationLog> logs = new ArrayList<>();

        // getter/setter
        public String getTaskId() { return taskId; }
        public void setTaskId(String taskId) { this.taskId = taskId; }

        public Long getTenantId() { return tenantId; }
        public void setTenantId(Long tenantId) { this.tenantId = tenantId; }

        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }

        public Integer getPercentage() { return percentage; }
        public void updatePercentage() {
            if (totalCount > 0) {
                percentage = (int) (processedCount * 100.0 / totalCount);
            }
        }

        public String getCurrentStep() { return currentStep; }
        public void setCurrentStep(String currentStep) { this.currentStep = currentStep; }

        public Integer getTotalCount() { return totalCount; }
        public void setTotalCount(Integer totalCount) { this.totalCount = totalCount; }

        public Integer getProcessedCount() { return processedCount; }
        public void incrementProcessedCount() { processedCount++; }

        public Integer getSuccessCount() { return successCount; }
        public void incrementSuccessCount() { successCount++; }

        public Integer getSkipCount() { return skipCount; }
        public void incrementSkipCount() { skipCount++; }

        public Integer getFailCount() { return failCount; }
        public void incrementFailCount() { failCount++; }

        public Integer getOverwriteCount() { return overwriteCount; }
        public void setOverwriteCount(Integer overwriteCount) { this.overwriteCount = overwriteCount; }

        public Integer getExistingCount() { return existingCount; }
        public void setExistingCount(Integer existingCount) { this.existingCount = existingCount; }

        public Long getStartTime() { return startTime; }
        public void setStartTime(Long startTime) { this.startTime = startTime; }

        public Long getEndTime() { return endTime; }
        public void setEndTime(Long endTime) { this.endTime = endTime; }

        public Long getElapsedTimeMs() {
            Long end = endTime != null ? endTime : System.currentTimeMillis();
            return startTime != null ? (end - startTime) : 0;
        }

        public Long getEstimatedRemainingMs() {
            if (totalCount == 0) return 0L;
            Long elapsed = getElapsedTimeMs();
            if (processedCount == 0) return 0L;
            double avgTimePerTask = elapsed / (double) processedCount;
            long remainingTasks = totalCount - processedCount;
            return (long) (avgTimePerTask * remainingTasks);
        }

        public String getErrorMessage() { return errorMessage; }
        public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }

        public List<GenerationLog> getLogs() { return logs; }
        public void addLog(String level, String routeName, String taskDate, String message) {
            GenerationLog log = new GenerationLog();
            log.setLevel(level);
            log.setRouteName(routeName);
            log.setTaskDate(taskDate);
            log.setMessage(message);
            log.setTime(DateUtils.dateTimeNow("HH:mm:ss"));
            logs.add(log);

            // 最多保留100条日志
            if (logs.size() > 100) {
                logs.remove(0);
            }
        }
    }
}
