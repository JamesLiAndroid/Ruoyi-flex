package com.ruoyi.inspection.service.impl;

import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.inspection.domain.InspectionCycle;
import com.ruoyi.inspection.domain.InspectionRoute;
import com.ruoyi.inspection.domain.InspectionTask;
import com.ruoyi.inspection.domain.InspectionTimePeriod;
import com.ruoyi.inspection.domain.vo.*;
import com.ruoyi.inspection.mapper.InspectionCycleMapper;
import com.ruoyi.inspection.mapper.InspectionRouteMapper;
import com.ruoyi.inspection.mapper.InspectionRoutePointMapper;
import com.ruoyi.inspection.mapper.InspectionTaskMapper;
import com.ruoyi.inspection.mapper.InspectionTimePeriodMapper;
import com.ruoyi.inspection.service.IRouteLockService;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 路线锁定服务实现类
 *
 * @author James (Developer Agent)
 * @date 2025-11-21
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class RouteLockServiceImpl implements IRouteLockService {

    @Resource
    private InspectionRouteMapper routeMapper;

    @Resource
    private InspectionRoutePointMapper routePointMapper;

    @Resource
    private InspectionTaskMapper taskMapper;

    @Resource
    private InspectionCycleMapper cycleMapper;

    @Resource
    private InspectionTimePeriodMapper periodMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean lockRoute(Long routeId, Long taskId) {
        // 1. 查询路线当前版本
        InspectionRoute route = routeMapper.selectOneById(routeId);
        if (route == null || route.getIsDeleted() == 1) {
            throw new ServiceException("路线不存在");
        }

        // 2. 使用乐观锁增加lock_count
        int updatedRows = routeMapper.lockRoute(routeId, route.getVersion());
        if (updatedRows == 0) {
            log.warn("路线锁定失败(版本冲突): routeId={}, version={}", routeId, route.getVersion());
            return false;
        }

        log.info("路线锁定成功: routeId={}, taskId={}, lockCount={}",
                routeId, taskId, route.getLockCount() + 1);

        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean unlockRouteAfterTaskCompletion(Long taskId) {
        return unlockRelatedConfigurations(taskId, "任务完成");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean unlockRouteAfterTaskDeletion(Long taskId) {
        return unlockRelatedConfigurations(taskId, "任务删除");
    }

    /**
     * 解锁任务关联的路线、周期、时段配置
     *
     * @param taskId 任务ID
     * @param reason 解锁原因（用于日志）
     * @return 是否解锁成功
     */
    private boolean unlockRelatedConfigurations(Long taskId, String reason) {
        // 1. 查询任务信息
        InspectionTask task = taskMapper.selectOneById(taskId);
        if (task == null) {
            log.warn("任务不存在，无需解锁: taskId={}", taskId);
            return false;
        }

        boolean success = true;

        // 2. 解锁路线
        if (task.getRouteId() != null) {
            InspectionRoute route = routeMapper.selectOneById(task.getRouteId());
            if (route != null && route.getLockCount() != null && route.getLockCount() > 0) {
                int rows = routeMapper.unlockRoute(task.getRouteId(), route.getVersion());
                if (rows > 0) {
                    log.info("{}解锁路线成功: routeId={}, taskId={}, lockCount: {} -> {}",
                            reason, task.getRouteId(), taskId, route.getLockCount(), route.getLockCount() - 1);
                } else {
                    log.warn("{}解锁路线失败（版本冲突）: routeId={}, taskId={}, version={}",
                            reason, task.getRouteId(), taskId, route.getVersion());
                    success = false;
                }
            }
        }

        // 3. 解锁周期
        if (task.getCycleId() != null) {
            InspectionCycle cycle = cycleMapper.selectOneById(task.getCycleId());
            if (cycle != null && cycle.getLockCount() != null && cycle.getLockCount() > 0) {
                // 注意：周期的decrementLockCount需要tenantId参数
                int rows = cycleMapper.decrementLockCount(
                        task.getCycleId(),
                        cycle.getVersion(),
                        task.getTenantId()
                );
                if (rows > 0) {
                    log.info("{}解锁周期成功: cycleId={}, taskId={}, lockCount: {} -> {}",
                            reason, task.getCycleId(), taskId, cycle.getLockCount(), cycle.getLockCount() - 1);
                } else {
                    log.warn("{}解锁周期失败（版本冲突）: cycleId={}, taskId={}, version={}",
                            reason, task.getCycleId(), taskId, cycle.getVersion());
                    success = false;
                }
            }
        }

        // 4. 解锁时段
        if (task.getPeriodId() != null) {
            InspectionTimePeriod period = periodMapper.selectOneById(task.getPeriodId());
            if (period != null && period.getLockCount() != null && period.getLockCount() > 0) {
                int rows = periodMapper.decrementLockCount(task.getPeriodId(), period.getVersion());
                if (rows > 0) {
                    log.info("{}解锁时段成功: periodId={}, taskId={}, lockCount: {} -> {}",
                            reason, task.getPeriodId(), taskId, period.getLockCount(), period.getLockCount() - 1);
                } else {
                    log.warn("{}解锁时段失败（版本冲突）: periodId={}, taskId={}, version={}",
                            reason, task.getPeriodId(), taskId, period.getVersion());
                    success = false;
                }
            }
        }

        return success;
    }

    @Override
    public RouteLockStatusVo getRouteLockStatus(Long routeId) {
        // 1. 查询路线锁定状态
        RouteLockStatusVo statusVo = routeMapper.selectLockStatus(routeId);
        if (statusVo == null) {
            throw new ServiceException("路线不存在");
        }

        // 2. 设置是否锁定标志
        statusVo.setIsLocked(statusVo.getLockCount() > 0);

        // 3. 查询相关任务（inspection_task表在story3.4中创建，暂返回空列表）
        statusVo.setRelatedTasks(new ArrayList<>());

        return statusVo;
    }

    @Override
    public List<RouteLockStatusVo> batchGetRouteLockStatus(List<Long> routeIds) {
        List<RouteLockStatusVo> result = new ArrayList<>();
        for (Long routeId : routeIds) {
            try {
                RouteLockStatusVo statusVo = getRouteLockStatus(routeId);
                result.add(statusVo);
            } catch (ServiceException e) {
                // 跳过不存在的路线
                log.warn("批量查询锁定状态时路线不存在: routeId={}", routeId);
            }
        }
        return result;
    }

    @Override
    public PointLockStatusVo getPointLockStatus(Long pointId) {
        PointLockStatusVo statusVo = new PointLockStatusVo();
        statusVo.setPointId(pointId);

        // 查询被锁定路线引用的数量
        int lockCount = routeMapper.checkPointLockedByRoutes(pointId);
        statusVo.setLockCount(lockCount);
        statusVo.setIsLocked(lockCount > 0);

        // 查询关联的锁定路线列表（简化实现）
        statusVo.setRelatedRoutes(new ArrayList<>());

        return statusVo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean manualLockRoute(Long routeId, String reason, Long operator) {
        InspectionRoute route = routeMapper.selectOneById(routeId);
        if (route == null || route.getIsDeleted() == 1) {
            throw new ServiceException("路线不存在");
        }

        int updatedRows = routeMapper.lockRoute(routeId, route.getVersion());
        if (updatedRows == 0) {
            throw new ServiceException("路线锁定失败，可能已被其他用户修改");
        }

        log.info("管理员手动锁定路线: routeId={}, reason={}, operator={}", routeId, reason, operator);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean manualUnlockRoute(Long routeId, String reason, Long operator) {
        InspectionRoute route = routeMapper.selectOneById(routeId);
        if (route == null || route.getIsDeleted() == 1) {
            throw new ServiceException("路线不存在");
        }

        if (route.getLockCount() <= 0) {
            throw new ServiceException("路线未锁定，无需解锁");
        }

        int updatedRows = routeMapper.unlockRoute(routeId, route.getVersion());
        if (updatedRows == 0) {
            throw new ServiceException("路线解锁失败，可能已被其他用户修改");
        }

        log.info("管理员手动解锁路线: routeId={}, reason={}, operator={}", routeId, reason, operator);
        return true;
    }

    @Override
    public int checkAndFixLockCountExceptions() {
        List<LockCountExceptionVo> exceptions = findLockCountExceptions();
        if (exceptions.isEmpty()) {
            log.info("锁定一致性检查完成，无异常");
            return 0;
        }

        log.warn("发现{}个lock_count异常，开始修复", exceptions.size());
        int fixedCount = fixAllLockCounts();
        log.info("修复完成，共修复{}条路线", fixedCount);

        return exceptions.size();
    }

    @Override
    public List<LockCountExceptionVo> findLockCountExceptions() {
        return routeMapper.selectLockCountExceptions();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int fixAllLockCounts() {
        return routeMapper.fixAllLockCounts();
    }

    @Override
    public boolean isRouteLocked(Long routeId) {
        InspectionRoute route = routeMapper.selectOneById(routeId);
        if (route == null) {
            return false;
        }
        return route.getLockCount() != null && route.getLockCount() > 0;
    }

    @Override
    public boolean isPointLocked(Long pointId) {
        int count = routeMapper.checkPointLockedByRoutes(pointId);
        return count > 0;
    }
}
