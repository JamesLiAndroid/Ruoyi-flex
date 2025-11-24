package com.ruoyi.inspection.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Date;

/**
 * 巡检任务列表视图对象
 *
 * @author James (Developer Agent)
 * @date 2025-11-22
 */
@Data
public class InspectionTaskVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 任务ID
     */
    private Long taskId;

    /**
     * 租户ID
     */
    private Long tenantId;

    /**
     * 所属部门ID
     */
    private Long deptId;

    /**
     * 所属部门名称
     */
    private String deptName;

    /**
     * 关联路线ID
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
     * 关联周期ID
     */
    private Long cycleId;

    /**
     * 周期名称
     */
    private String cycleName;

    /**
     * 周期类型
     */
    private String cycleType;

    /**
     * 关联时段ID
     */
    private Long periodId;

    /**
     * 时段名称
     */
    private String periodName;

    /**
     * 任务日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate taskDate;

    /**
     * 任务状态（NOT_STARTED=未开始, IN_PROGRESS=进行中, COMPLETED=已完成）
     */
    private String status;

    /**
     * 巡检点数量
     */
    private Integer pointCount;

    /**
     * 乐观锁版本号
     */
    private Integer version;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 创建人
     */
    private Long createBy;

    /**
     * 创建人姓名
     */
    private String createByName;
}
