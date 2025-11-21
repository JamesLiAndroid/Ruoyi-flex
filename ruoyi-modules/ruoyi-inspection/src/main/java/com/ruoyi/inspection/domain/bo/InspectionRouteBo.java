package com.ruoyi.inspection.domain.bo;

import java.util.List;

import com.ruoyi.inspection.domain.InspectionRoute;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

/**
 * 巡检路线BO（用于新增/编辑）
 *
 * @author James (Developer Agent)
 * @date 2025-11-18
 */
@Data
@AutoMapper(target = InspectionRoute.class)
public class InspectionRouteBo {

    /**
     * 路线ID（编辑时使用）
     */
    private Long routeId;

    /**
     * 路线名称
     */
    private String routeName;

    /**
     * 路线编号
     */
    private String routeCode;

    /**
     * 所属部门ID
     */
    private Long deptId;

    /**
     * 路线类别
     */
    private String routeCategory;

    /**
     * 关联周期ID
     */
    private Long cycleId;

    /**
     * 关联时段ID
     */
    private Long periodId;

    /**
     * 是否启用（0=禁用 1=启用）
     */
    private Integer isEnabled;

    /**
     * 备注信息
     */
    private String remark;

    /**
     * 版本号（乐观锁）
     */
    private Integer version;

    /**
     * 点位列表（新增/编辑路线时使用）
     */
    private List<RoutePointBo> points;
}
