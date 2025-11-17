package com.ruoyi.inspection.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import com.mybatisflex.annotation.Column;
import com.ruoyi.inspection.domain.InspectionCycle;
import com.ruoyi.inspection.domain.config.*;
import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

/**
 * 巡检周期业务对象
 *
 * 用于接收前端传来的巡检周期数据，支持新增和修改操作。
 * 包含数据校验注解，确保数据合法性。
 *
 * @author James (Developer Agent)
 * @date 2025-11-16
 */
@Data
@AutoMapper(target = InspectionCycle.class)
public class InspectionCycleBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 巡检周期ID
     * 新增时不需要，修改时必须提供
     */
    @NotNull(message = "周期ID不能为空", groups = {EditGroup.class})
    @Column(value = "cycle_id")
    private Long cycleId;

    /**
     * 周期名称
     * 必填字段，同一租户内唯一
     */
    @NotBlank(message = "周期名称不能为空", groups = {AddGroup.class, EditGroup.class})
    @Size(max = 100, message = "周期名称长度不能超过100个字符")
    @Column(value = "cycle_name")
    private String cycleName;

    /**
     * 周期类型
     * 必填字段，数据字典值：DAILY、WEEKLY、MONTHLY、YEARLY、AD_HOC
     */
    @NotBlank(message = "周期类型不能为空", groups = {AddGroup.class, EditGroup.class})
    @Size(max = 20, message = "周期类型长度不能超过20个字符")
    @Column(value = "cycle_type")
    private String cycleType;

    /**
     * 生效日期
     * 必填字段，格式：YYYY-MM-DD
     */
    @NotNull(message = "生效日期不能为空", groups = {AddGroup.class, EditGroup.class})
    @Column(value = "effective_date")
    private LocalDate effectiveDate;

    /**
     * 失效日期
     * 可选字段，格式：YYYY-MM-DD
     */
    @Column(value = "expiry_date")
    private LocalDate expiryDate;

    /**
     * 是否启用
     * 必填字段，0=禁用，1=启用
     */
    @NotNull(message = "启用状态不能为空", groups = {AddGroup.class, EditGroup.class})
    @Column(value = "is_enabled")
    private Integer isEnabled;

    /**
     * 备注
     * 可选字段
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

    // === 周期类型特定配置字段 ===
    // 用于前端表单提交时的便利性，最终会序列化为config_json

    /**
     * 执行星期数组（WEEKLY类型使用）
     * 值范围1-7，1=周一，2=周二，...，7=周日
     */
    private List<Integer> weekdays;

    /**
     * 执行日期数组（MONTHLY类型使用）
     * 值范围1-31
     */
    private List<Integer> days;

    /**
     * 无效日期处理策略（MONTHLY、YEARLY类型使用）
     * SKIP或LAST_DAY
     */
    private String invalidDayStrategy;

    /**
     * 执行日期数组（YEARLY、AD_HOC类型使用）
     * YEARLY类型格式：["01-01","06-01"]
     * AD_HOC类型格式：["2025-11-05","2025-11-15"]
     */
    private List<String> dates;
}
