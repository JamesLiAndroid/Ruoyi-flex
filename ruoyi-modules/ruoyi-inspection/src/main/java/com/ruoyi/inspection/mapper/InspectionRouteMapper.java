package com.ruoyi.inspection.mapper;

import com.mybatisflex.core.BaseMapper;
import com.ruoyi.inspection.domain.vo.LockCountExceptionVo;
import com.ruoyi.inspection.domain.vo.RouteLockStatusVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import com.ruoyi.inspection.domain.InspectionRoute;

import java.util.Date;
import java.util.List;

/**
 * 巡检路线Mapper接口
 *
 * @author James (Developer Agent)
 * @date 2025-11-18
 */
@Mapper
public interface InspectionRouteMapper extends BaseMapper<InspectionRoute> {

    /**
     * 锁定路线（原子更新lock_count）
     *
     * @param routeId 路线ID
     * @param version 版本号
     * @return 更新行数
     */
    int lockRoute(@Param("routeId") Long routeId, @Param("version") Integer version);

    /**
     * 解锁路线（原子更新lock_count）
     *
     * @param routeId 路线ID
     * @param version 版本号
     * @return 更新行数
     */
    int unlockRoute(@Param("routeId") Long routeId, @Param("version") Integer version);

    /**
     * 查询锁定状态
     *
     * @param routeId 路线ID
     * @return 锁定状态VO
     */
    RouteLockStatusVo selectLockStatus(@Param("routeId") Long routeId);

    /**
     * 查询lock_count异常的路线
     *
     * @return 异常列表
     */
    List<LockCountExceptionVo> selectLockCountExceptions();

    /**
     * 修复所有lock_count
     *
     * @return 更新的路线数量
     */
    int fixAllLockCounts();

    /**
     * 检查点位是否被锁定路线引用
     *
     * @param pointId 点位ID
     * @return 引用的锁定路线数量
     */
    int checkPointLockedByRoutes(@Param("pointId") Long pointId);

    /**
     * 查询引用该路线的任务数量
     *
     * @param routeId 路线ID
     * @return 任务数量
     */
    @Select("SELECT COUNT(*) FROM inspection_task WHERE route_id = #{routeId} AND is_deleted = 0")
    int countReferencedTasks(@Param("routeId") Long routeId);

    /**
     * 根据部门ID查询部门名称
     *
     * @param deptId 部门ID
     * @return 部门名称
     */
    @Select("SELECT dept_name FROM sys_dept WHERE dept_id = #{deptId}")
    String selectDeptNameById(@Param("deptId") Long deptId);

    /**
     * 查询路线的最大更新时间
     *
     * @return 最大更新时间
     */
    @Select("SELECT MAX(update_time) FROM inspection_route WHERE is_deleted = 0")
    Date selectMaxUpdateTime();
}
