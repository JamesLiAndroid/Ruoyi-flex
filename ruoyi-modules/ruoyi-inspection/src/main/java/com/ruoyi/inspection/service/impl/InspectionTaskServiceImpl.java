package com.ruoyi.inspection.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.mybatisflex.core.paginate.Page;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.orm.core.page.PageQuery;
import com.ruoyi.common.orm.core.page.TableDataInfo;
import com.ruoyi.common.orm.core.service.impl.BaseServiceImpl;
import com.ruoyi.inspection.domain.bo.InspectionTaskBo;
import com.ruoyi.inspection.domain.bo.TaskGenerationBo;
import com.ruoyi.inspection.domain.vo.*;
import com.ruoyi.inspection.domain.InspectionTask;
import com.ruoyi.inspection.mapper.InspectionTaskMapper;
import com.ruoyi.inspection.service.CycleMatchService;
import com.ruoyi.inspection.service.IInspectionTaskService;
import com.ruoyi.inspection.service.IRouteLockService;
import com.ruoyi.inspection.service.TaskGenerationService;
import lombok.extern.slf4j.Slf4j;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;

import com.ruoyi.inspection.domain.InspectionRoute;
import com.ruoyi.inspection.domain.InspectionCycle;
import com.ruoyi.inspection.mapper.InspectionRouteMapper;
import com.ruoyi.inspection.mapper.InspectionCycleMapper;

/**
 * 巡检任务Service实现
 *
 * @author James (Developer Agent)
 * @date 2025-11-21
 */
@Slf4j
@Service
public class InspectionTaskServiceImpl extends BaseServiceImpl<InspectionTaskMapper, InspectionTask> implements IInspectionTaskService {

    @Resource
    private TaskGenerationService generationService;

    @Resource
    private Executor taskGenerationExecutor;

    @Resource
    private InspectionTaskMapper taskMapper;

    @Resource
    private IRouteLockService routeLockService;

    @Resource
    private CycleMatchService cycleMatchService;

    @Resource
    private InspectionRouteMapper routeMapper;

    @Resource
    private InspectionCycleMapper cycleMapper;

    // ==================== Story 3.6 新增方法 ====================

    @Override
    public TableDataInfo<InspectionTaskVo> selectTaskPage(InspectionTaskBo bo) {
        // 使用 PageHelper 进行分页
        com.github.pagehelper.PageHelper.startPage(bo.getPageNum(), bo.getPageSize());

        // 调用 Mapper 查询
        List<InspectionTaskVo> list = taskMapper.selectTaskPage(bo);

        // PageHelper 会自动将 List 转换为 Page 对象
        com.github.pagehelper.Page<InspectionTaskVo> pageInfo = (com.github.pagehelper.Page<InspectionTaskVo>) list;

        // 构建 MyBatis-Flex 的 Page 对象
        Page<InspectionTaskVo> page = new Page<>();
        page.setRecords(list);
        page.setTotalRow(pageInfo.getTotal());
        page.setPageNumber(pageInfo.getPageNum());
        page.setPageSize(pageInfo.getPageSize());

        return TableDataInfo.build(page);
    }

    @Override
    public InspectionTaskDetailVo selectTaskDetailById(Long taskId) {
        // 查询任务详情
        InspectionTaskDetailVo vo = taskMapper.selectTaskDetailById(taskId);

        if (ObjectUtil.isNull(vo)) {
            throw new ServiceException("任务不存在或已被删除");
        }

        // 解析周期快照 JSON
        if (StrUtil.isNotBlank(vo.getCycleSnapshot())) {
            try {
                Map<String, Object> cycleData = JSONUtil.toBean(vo.getCycleSnapshot(), Map.class);
                vo.setCycleSnapshotData(cycleData);
            } catch (Exception e) {
                log.warn("解析周期快照失败: taskId={}", taskId, e);
            }
        }

        // 解析时段快照 JSON
        if (StrUtil.isNotBlank(vo.getPeriodSnapshot())) {
            try {
                Map<String, Object> periodData = JSONUtil.toBean(vo.getPeriodSnapshot(), Map.class);
                vo.setPeriodSnapshotData(periodData);
            } catch (Exception e) {
                log.warn("解析时段快照失败: taskId={}", taskId, e);
            }
        }

        // 查询巡检点列表
        List<TaskPointVo> points = taskMapper.selectTaskPoints(taskId);

        // 为每个巡检点加载巡查项目
        if (points != null && !points.isEmpty()) {
            for (TaskPointVo point : points) {
                List<TaskItemVo> items = taskMapper.selectItemsByPointId(point.getPointId());
                point.setItems(items);
            }
        }

        vo.setPoints(points);

        return vo;
    }

    @Override
    public List<TaskPointVo> selectTaskPoints(Long taskId) {
        // 先检查任务是否存在
        InspectionTask task = this.getById(taskId);
        if (ObjectUtil.isNull(task)) {
            throw new ServiceException("任务不存在或已被删除");
        }

        // 查询巡检点列表
        List<TaskPointVo> points = taskMapper.selectTaskPoints(taskId);

        // 为每个巡检点加载巡查项目
        if (points != null && !points.isEmpty()) {
            for (TaskPointVo point : points) {
                List<TaskItemVo> items = taskMapper.selectItemsByPointId(point.getPointId());
                point.setItems(items);
            }
        }

        return points;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteTaskByIds(Long[] taskIds) {
        if (ObjectUtil.isEmpty(taskIds)) {
            throw new ServiceException("请选择要删除的任务");
        }

        int deleteCount = 0;

        // 逐个删除（执行完整的业务校验）
        for (Long taskId : taskIds) {
            // 1. 检查任务是否存在
            InspectionTask task = this.getById(taskId);
            if (ObjectUtil.isNull(task)) {
                continue; // 跳过不存在的记录
            }

            // 2. 检查任务状态（只能删除未开始的任务）
            if (!"NOT_STARTED".equals(task.getStatus())) {
                throw new ServiceException("任务【" + taskId + "】已开始或已完成，无法删除");
            }

            // 3. 执行软删除
            boolean removed = this.removeById(taskId);
            if (removed) {
                // 4. 解锁路线、周期、时段（Story 3.3）
                try {
                    boolean unlocked = routeLockService.unlockRouteAfterTaskDeletion(taskId);
                    if (unlocked) {
                        log.info("删除任务后解锁成功: taskId={}", taskId);
                    } else {
                        log.warn("删除任务后解锁失败（可能版本冲突）: taskId={}", taskId);
                        // 注意：解锁失败不影响删除操作，只记录日志
                    }
                } catch (Exception e) {
                    log.error("删除任务后解锁异常: taskId=" + taskId, e);
                    // 注意：解锁异常不影响删除操作，只记录日志
                }

                deleteCount++;
            }
        }

        return deleteCount;
    }

    // ==================== Story 3.4 已有方法 ====================

    @Override
    public TaskEstimationVo estimateGeneration(TaskGenerationBo bo) {
        // 输入校验
        if (bo.getStartDate() == null || bo.getEndDate() == null) {
            throw new ServiceException("开始日期和结束日期不能为空");
        }

        if (bo.getEndDate().isBefore(bo.getStartDate())) {
            throw new ServiceException("结束日期不能早于开始日期");
        }

        // 检查日期范围（最多180天，即半年）
        long daysBetween = bo.getStartDate().datesUntil(bo.getEndDate().plusDays(1)).count();
        if (daysBetween > 180) {
            throw new ServiceException("日期范围不能超过180天");
        }

        // 检查路线数量（最多100条）
        if (bo.getRouteIds().size() > 100) {
            throw new ServiceException("一次最多选择100条路线");
        }

        return calculateEstimation(bo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String generateTasksAsync(TaskGenerationBo bo) {
        // 先预估
        TaskEstimationVo estimation = estimateGeneration(bo);

        // 生成唯一任务ID
        String taskId = UUID.randomUUID().toString();

        // 初始化进度（在异步执行前必须先初始化，否则查询进度时会失败）
        generationService.initProgress(taskId);

        // 异步执行任务生成
        CompletableFuture.runAsync(() -> {
            try {
                generationService.generateTasks(taskId, bo);
            } catch (Exception e) {
                log.error("异步任务生成异常: taskId=" + taskId, e);
            }
        }, taskGenerationExecutor);

        return taskId;
    }

    @Override
    public TaskGenerationProgressVo getGenerationProgress(String taskId) {
        return generationService.getProgress(taskId);
    }

    @Override
    public void cancelGeneration(String taskId) {
        generationService.cancelGeneration(taskId);
    }

    /**
     * 计算预估结果
     */
    private TaskEstimationVo calculateEstimation(TaskGenerationBo bo) {
        TaskEstimationVo vo = new TaskEstimationVo();
        List<RouteEstimationDetail> details = new ArrayList<>();

        int totalEstimated = 0;
        int existingCount = 0;

        // 1. 查询选中的路线
        List<InspectionRoute> routes = routeMapper.selectListByIds(bo.getRouteIds());
        if (routes.isEmpty()) {
            vo.setTotalEstimated(0);
            vo.setExistingCount(0);
            vo.setWillGenerate(0);
            vo.setWillOverwrite(0);
            vo.setDetails(details);
            return vo;
        }

        // 2. 生成日期范围列表
        List<LocalDate> dateRange = generateDateRange(bo.getStartDate(), bo.getEndDate());

        // 3. 遍历每条路线，计算预估任务数
        for (InspectionRoute route : routes) {
            // 查询路线关联的周期
            if (route.getCycleId() == null) {
                log.warn("路线未关联周期: routeId={}", route.getRouteId());
                continue;
            }

            InspectionCycle cycle = cycleMapper.selectById(route.getCycleId());
            if (cycle == null || cycle.getIsEnabled() == null || cycle.getIsEnabled() == 0) {
                log.warn("路线关联的周期不存在或未启用: routeId={}, cycleId={}", route.getRouteId(), route.getCycleId());
                continue;
            }

            // 统计该路线的预估任务数
            int routeEstimatedCount = 0;
            for (LocalDate date : dateRange) {
                if (cycleMatchService.matchCycleRule(cycle, date)) {
                    routeEstimatedCount++;
                }
            }

            totalEstimated += routeEstimatedCount;

            // 查询该路线在指定日期范围内已存在的任务数
            int routeExistingCount = taskMapper.countExistingTasks(
                route.getRouteId(),
                bo.getStartDate(),
                bo.getEndDate()
            );
            existingCount += routeExistingCount;

            // 构建明细
            RouteEstimationDetail detail = new RouteEstimationDetail();
            detail.setRouteId(route.getRouteId());
            detail.setRouteName(route.getRouteName());
            detail.setEstimatedCount(routeEstimatedCount);
            detail.setExistingCount(routeExistingCount);
            detail.setWillGenerateCount(bo.getOverwrite() ? routeEstimatedCount : Math.max(0, routeEstimatedCount - routeExistingCount));
            detail.setCycleType(cycle.getCycleType());
            detail.setCycleName(cycle.getCycleName());
            detail.setDescription(generateCycleDescription(cycle));

            details.add(detail);
        }

        // 4. 计算实际生成数和覆盖数
        int willGenerate;
        int willOverwrite;

        if (bo.getOverwrite()) {
            // 覆盖模式：生成全部预估任务，覆盖已存在的任务
            willGenerate = totalEstimated;
            willOverwrite = existingCount;
        } else {
            // 非覆盖模式：只生成不存在的任务
            willGenerate = Math.max(0, totalEstimated - existingCount);
            willOverwrite = 0;
        }

        vo.setTotalEstimated(totalEstimated);
        vo.setExistingCount(existingCount);
        vo.setWillGenerate(willGenerate);
        vo.setWillOverwrite(willOverwrite);
        vo.setDetails(details);

        return vo;
    }

    /**
     * 生成日期范围列表
     */
    private List<LocalDate> generateDateRange(LocalDate startDate, LocalDate endDate) {
        List<LocalDate> dates = new ArrayList<>();
        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            dates.add(current);
            current = current.plusDays(1);
        }
        return dates;
    }

    /**
     * 生成周期描述
     */
    private String generateCycleDescription(InspectionCycle cycle) {
        String cycleType = cycle.getCycleType();
        String configJson = cycle.getConfigJson();

        try {
            com.alibaba.fastjson2.JSONObject config = com.alibaba.fastjson2.JSONObject.parseObject(configJson);

            switch (cycleType) {
                case "DAILY":
                    return "每日执行";
                case "WEEKLY": {
                    List<Integer> weekdays = config.getJSONArray("weekdays").toList(Integer.class);
                    String days = weekdays.stream()
                        .map(this::weekdayToString)
                        .collect(Collectors.joining("、"));
                    return "每周" + days;
                }
                case "MONTHLY": {
                    List<Integer> days = config.getJSONArray("days").toList(Integer.class);
                    String dayStr = days.stream()
                        .map(d -> d + "号")
                        .collect(Collectors.joining("、"));
                    return "每月" + dayStr;
                }
                case "YEARLY": {
                    List<String> dates = config.getJSONArray("dates").toList(String.class);
                    String dateStr = String.join("、", dates);
                    return "每年" + dateStr;
                }
                case "AD_HOC": {
                    List<String> dates = config.getJSONArray("dates").toList(String.class);
                    return "临时巡检：" + String.join("、", dates);
                }
                default:
                    return cycleType;
            }
        } catch (Exception e) {
            log.warn("解析周期描述失败: cycleId={}", cycle.getCycleId(), e);
            return cycleType;
        }
    }

    /**
     * 星期几转换为中文
     */
    private String weekdayToString(int weekday) {
        switch (weekday) {
            case 1: return "一";
            case 2: return "二";
            case 3: return "三";
            case 4: return "四";
            case 5: return "五";
            case 6: return "六";
            case 7: return "日";
            default: return String.valueOf(weekday);
        }
    }
}
