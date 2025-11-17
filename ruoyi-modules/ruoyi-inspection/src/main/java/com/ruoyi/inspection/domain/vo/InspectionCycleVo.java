package com.ruoyi.inspection.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import com.mybatisflex.annotation.Column;
import com.ruoyi.inspection.domain.InspectionCycle;
import com.ruoyi.common.core.annotation.Excel;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

/**
 * 巡检周期视图对象
 *
 * 用于返回给前端的巡检周期数据，包含：
 * - 基本信息（周期字段）
 * - 显示标签（数据字典转换）
 * - 关联信息（部门名称、路线数量、时段名称等）
 * - 锁定状态（用于编辑保护）
 *
 * @author James (Developer Agent)
 * @date 2025-11-16
 */
@Data
@AutoMapper(target = InspectionCycle.class)
public class InspectionCycleVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 巡检周期ID
     */
    @Column(value = "cycle_id")
    private Long cycleId;

    /**
     * 周期名称
     */
    @Excel(name = "周期名称")
    @Column(value = "cycle_name")
    private String cycleName;

    /**
     * 周期类型（数据字典值）
     * 示例：DAILY、WEEKLY、MONTHLY、YEARLY、AD_HOC
     */
    @Column(value = "cycle_type")
    private String cycleType;

    /**
     * 周期类型标签（用于前端显示）
     * 通过数据字典转换得到，如："每日"、"每周"、"每月"
     */
    @Excel(name = "周期类型")
    private String cycleTypeLabel;

    /**
     * 周期配置JSON
     */
    @Column(value = "config_json")
    private String configJson;

    /**
     * 关联的时段定义ID
     * 逻辑外键，关联inspection_time_period.period_id
     */
    @Column(value = "period_id")
    private Long periodId;

    /**
     * 时段名称（关联查询）
     */
    private String periodName;

    /**
     * 执行星期（每周周期）
     * 1-7（周一到周日）
     */
    private List<Integer> weekdays;

    /**
     * 执行日期（每月周期）
     * 1-31表示每月的某一天
     */
    private List<Integer> days;

    /**
     * 执行日期列表（每年周期和临时周期）
     * 格式：MM-dd（每年）或yyyy-MM-dd（临时）
     */
    private List<String> dates;

    /**
     * 无效日期处理策略
     * SKIP=跳过，LAST_DAY=使用当月最后一天
     */
    private String invalidDayStrategy;

    /**
     * 生效日期
     */
    @Excel(name = "生效日期", width = 20, dateFormat = "yyyy-MM-dd")
    @Column(value = "effective_date")
    private LocalDate effectiveDate;

    /**
     * 失效日期
     */
    @Excel(name = "失效日期", width = 20, dateFormat = "yyyy-MM-dd")
    @Column(value = "expiry_date")
    private LocalDate expiryDate;

    /**
     * 是否启用
     * 0=禁用，1=启用
     */
    @Excel(name = "是否启用")
    @Column(value = "is_enabled")
    private Integer isEnabled;

    /**
     * 是否启用标签（用于前端显示）
     * "启用" 或 "禁用"
     */
    private String isEnabledLabel;

    /**
     * 锁定计数器
     * 记录有多少个任务正在使用该周期配置
     */
    @Excel(name = "锁定次数")
    @Column(value = "lock_count")
    private Integer lockCount;

    /**
     * 版本号（乐观锁）
     */
    @Column(value = "version")
    private Integer version;

    /**
     * 备注
     */
    @Excel(name = "备注")
    @Column(value = "remark")
    private String remark;

    /**
     * 租户ID
     */
    @Column(value = "tenant_id")
    private Long tenantId;

    /**
     * 删除标记
     */
    @Column(value = "is_deleted")
    private Integer isDeleted;
}
