package com.ruoyi.inspection.mapper;

import com.mybatisflex.core.BaseMapper;
import com.ruoyi.inspection.domain.InspectionPoint;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 巡检点位 Mapper接口
 *
 * @author James (Developer Agent)
 * @date 2025-11-10
 */
@Mapper
public interface InspectionPointMapper extends BaseMapper<InspectionPoint> {

    /**
     * 根据部门ID查询部门名称
     *
     * @param deptId 部门ID
     * @return 部门名称
     */
    @Select("SELECT dept_name FROM sys_dept WHERE dept_id = #{deptId}")
    String selectDeptNameById(@Param("deptId") Long deptId);

}
