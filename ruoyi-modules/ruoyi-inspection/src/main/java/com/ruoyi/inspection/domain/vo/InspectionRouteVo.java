package com.ruoyi.inspection.domain.vo;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import com.ruoyi.inspection.domain.InspectionRoute;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

/**
 * 巡检路线VO（用于列表查询和详情展示）
 *
 * @author James (Developer Agent)
 * @date 2025-11-18
 */
@Data
@AutoMapper(target = InspectionRoute.class)
public class InspectionRouteVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 路线ID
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
     * 所属部门名称
     */
    private String deptName;

    /**
     * 路线类别
     */
    private String routeCategory;

    /**
     * 路线类别标签
     */
    private String routeCategoryLabel;

    /**
     * 关联周期ID
     */
    private Long cycleId;

    /**
     * 关联周期名称
     */
    private String cycleName;

    /**
     * 关联时段ID
     */
    private Long periodId;

    /**
     * 关联时段名称
     */
    private String periodName;

    /**
     * 是否启用（0=禁用 1=启用）
     */
    private Integer isEnabled;

    /**
     * 锁定计数器
     */
    private Integer lockCount;

    /**
     * 备注信息
     */
    private String remark;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;

    /**
     * 点位列表（详情查询时使用）
     */
    private List<RoutePointVo> points;
}
