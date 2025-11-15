package com.ruoyi.inspection.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import com.mybatisflex.annotation.Column;
import com.ruoyi.inspection.domain.InspectionTimePeriod;
import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 时段定义业务对象
 *
 * 用于接收前端传来的时段定义数据，支持新增和修改操作。
 * 包含数据校验注解，确保数据合法性。
 *
 * @author James (Developer Agent)
 * @date 2025-11-13
 */
@Data
@AutoMapper(target = InspectionTimePeriod.class)  // 自动生成映射器（双向转换）
public class InspectionTimePeriodBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 时段定义ID
     * 新增时不需要，修改时必须提供
     */
    @NotNull(message = "时段定义ID不能为空", groups = {EditGroup.class})
    @Column(value = "period_id")
    private Long periodId;

    /**
     * 时段名称
     * 必填字段，长度限制50字符
     */
    @NotBlank(message = "时段名称不能为空", groups = {AddGroup.class, EditGroup.class})
    @Size(max = 50, message = "时段名称长度不能超过50个字符")
    @Column(value = "period_name")
    private String periodName;

    /**
     * 时段类别
     * 必填字段，数据字典值
     */
    @NotBlank(message = "时段类别不能为空", groups = {AddGroup.class, EditGroup.class})
    @Size(max = 50, message = "时段类别长度不能超过50个字符")
    @Column(value = "period_category")
    private String periodCategory;

    /**
     * 备注
     * 可选字段，长度限制500字符
     */
    @Size(max = 500, message = "备注长度不能超过500个字符")
    @Column(value = "remark")
    private String remark;

    /**
     * 版本号（乐观锁）
     * 修改时必须提供，用于并发控制
     */
    @NotNull(message = "版本号不能为空", groups = {EditGroup.class})
    @Column(value = "version")
    private Integer version;
}