package com.ruoyi.inspection.mapper;

import com.mybatisflex.core.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import com.ruoyi.inspection.domain.InspectionRoute;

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
}
