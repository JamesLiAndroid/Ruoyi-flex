package com.ruoyi.inspection.service;

import com.ruoyi.inspection.domain.vo.LockCountExceptionVo;
import com.ruoyi.inspection.domain.vo.PointLockStatusVo;
import com.ruoyi.inspection.domain.vo.RouteLockStatusVo;

import java.util.List;

/**
 * 路线锁定服务接口
 *
 * @author James (Developer Agent)
 * @date 2025-11-21
 */
public interface IRouteLockService {

    /**
     * 锁定路线（任务生成时调用）
     *
     * @param routeId 路线ID
     * @param taskId  任务ID
     * @return 是否锁定成功
     */
    boolean lockRoute(Long routeId, Long taskId);

    /**
     * 解锁路线（任务完成时调用）
     *
     * @param taskId 任务ID
     * @return 是否解锁成功
     */
    boolean unlockRouteAfterTaskCompletion(Long taskId);

    /**
     * 解锁路线（任务删除时调用）
     *
     * @param taskId 任务ID
     * @return 是否解锁成功
     */
    boolean unlockRouteAfterTaskDeletion(Long taskId);

    /**
     * 查询路线锁定状态
     *
     * @param routeId 路线ID
     * @return 锁定状态VO
     */
    RouteLockStatusVo getRouteLockStatus(Long routeId);

    /**
     * 批量查询路线锁定状态
     *
     * @param routeIds 路线ID列表
     * @return 锁定状态VO列表
     */
    List<RouteLockStatusVo> batchGetRouteLockStatus(List<Long> routeIds);

    /**
     * 查询点位锁定状态
     *
     * @param pointId 点位ID
     * @return 点位锁定状态VO
     */
    PointLockStatusVo getPointLockStatus(Long pointId);

    /**
     * 手动锁定路线（管理员工具）
     *
     * @param routeId  路线ID
     * @param reason   锁定原因
     * @param operator 操作人ID
     * @return 是否锁定成功
     */
    boolean manualLockRoute(Long routeId, String reason, Long operator);

    /**
     * 手动解锁路线（管理员工具）
     *
     * @param routeId  路线ID
     * @param reason   解锁原因
     * @param operator 操作人ID
     * @return 是否解锁成功
     */
    boolean manualUnlockRoute(Long routeId, String reason, Long operator);

    /**
     * 检查并修复所有lock_count异常
     *
     * @return 修复的异常数量
     */
    int checkAndFixLockCountExceptions();

    /**
     * 查询所有lock_count异常的路线
     *
     * @return 异常列表
     */
    List<LockCountExceptionVo> findLockCountExceptions();

    /**
     * 修复所有lock_count异常
     *
     * @return 修复的路线数量
     */
    int fixAllLockCounts();

    /**
     * 检查路线是否已锁定
     *
     * @param routeId 路线ID
     * @return 是否已锁定
     */
    boolean isRouteLocked(Long routeId);

    /**
     * 检查点位是否被锁定路线引用
     *
     * @param pointId 点位ID
     * @return 是否已锁定
     */
    boolean isPointLocked(Long pointId);
}
