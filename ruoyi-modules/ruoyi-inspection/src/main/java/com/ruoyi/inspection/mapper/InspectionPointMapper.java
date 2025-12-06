package com.ruoyi.inspection.mapper;

import com.mybatisflex.core.BaseMapper;
import com.ruoyi.inspection.domain.InspectionPoint;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Date;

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

    /**
     * 查询点位的最大更新时间
     *
     * @return 最大更新时间
     */
    @Select("SELECT MAX(update_time) FROM inspection_point WHERE del_flag = 0")
    Date selectMaxUpdateTime();

}
