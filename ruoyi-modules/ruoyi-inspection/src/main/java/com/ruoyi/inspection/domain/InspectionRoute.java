package com.ruoyi.inspection.domain;

import java.io.Serial;
import java.util.Date;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import com.ruoyi.common.orm.core.domain.BaseEntity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 巡检路线实体类
 *
 * @author James (Developer Agent)
 * @date 2025-11-18
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Table(value = "inspection_route")
public class InspectionRoute extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 路线ID（主键）
     */
    @Id(keyType = KeyType.Auto)
    private Long routeId;

    /**
     * 路线名称（同一租户内唯一）
     */
    @NotBlank(message = "路线名称不能为空")
    @Size(max = 100, message = "路线名称长度不能超过100个字符")
    private String routeName;

    /**
     * 路线编号（同一租户内唯一）
     */
    @NotBlank(message = "路线编号不能为空")
    @Size(max = 50, message = "路线编号长度不能超过50个字符")
    private String routeCode;

    /**
     * 所属部门ID
     */
    @NotNull(message = "所属部门不能为空")
    private Long deptId;

    /**
     * 所属部门名称（非数据库字段，用于查询结果展示）
     */
    @Column(ignore = true)
    private String deptName;

    /**
     * 路线类别（数据字典：inspection_route_category）
     */
    private String routeCategory;

    /**
     * 关联周期ID
     */
    private Long cycleId;

    /**
     * 关联周期名称（非数据库字段，用于查询结果展示）
     */
    @Column(ignore = true)
    private String cycleName;

    /**
     * 关联时段ID
     */
    private Long periodId;

    /**
     * 关联时段名称（非数据库字段，用于查询结果展示）
     */
    @Column(ignore = true)
    private String periodName;

    /**
     * 是否启用（0=禁用 1=启用）
     */
    private Integer isEnabled;

    /**
     * 锁定计数器（有未完成任务时 > 0，锁定不可修改）
     */
    private Integer lockCount;

    /**
     * 备注信息
     */
    @Size(max = 500, message = "备注信息长度不能超过500个字符")
    private String remark;

    /**
     * 删除标志（0=未删除 1=已删除）
     */
    private Integer isDeleted;

    /**
     * 删除时间
     */
    private Date deleteTime;

    /**
     * 删除人ID
     */
    private Long deleteBy;
}
