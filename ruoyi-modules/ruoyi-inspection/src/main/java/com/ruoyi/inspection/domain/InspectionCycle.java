package com.ruoyi.inspection.domain;

import java.io.Serial;
import java.time.LocalDate;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import com.mybatisflex.annotation.Column;
import com.ruoyi.common.orm.core.domain.BaseEntity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 巡检周期实体类
 *
 * 用于定义巡检任务的执行周期，支持多种周期类型：
 * - 每日(DAILY): 每天固定时段执行
 * - 每周(WEEKLY): 每周指定星期几执行
 * - 每月(MONTHLY): 每月指定日期执行
 * - 每年(YEARLY): 每年指定月份和日期执行
 * - 临时(AD_HOC): 一次性任务，指定具体日期执行
 *
 * 特性：
 * - 多租户隔离（tenant_id）
 * - 乐观锁并发控制（version字段）
 * - 软删除支持（is_deleted字段）
 * - 锁定机制（lock_count字段，防止周期配置被修改）
 *
 * @author James (Developer Agent)
 * @date 2025-11-16
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Table(value = "inspection_cycle")
public class InspectionCycle extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 巡检周期ID（主键）
     */
    @Id(keyType = KeyType.Auto)
    private Long cycleId;

    /**
     * 周期名称
     * 同一租户内唯一，不可重复
     */
    @NotBlank(message = "周期名称不能为空")
    @Size(max = 100, message = "周期名称长度不能超过100个字符")
    @Column(value = "cycle_name")
    private String cycleName;

    /**
     * 周期类型
     * 数据字典值：DAILY、WEEKLY、MONTHLY、YEARLY、AD_HOC
     */
    @NotBlank(message = "周期类型不能为空")
    @Size(max = 20, message = "周期类型长度不能超过20个字符")
    @Column(value = "cycle_type")
    private String cycleType;

    /**
     * 周期配置JSON
     * 存储周期类型特定配置，格式根据cycle_type动态变化
     * 示例：{"type":"WEEKLY","weekdays":[1,3,5]}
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
     * 生效日期
     * 格式：YYYY-MM-DD
     */
    @NotNull(message = "生效日期不能为空")
    @Column(value = "effective_date")
    private LocalDate effectiveDate;

    /**
     * 失效日期
     * 格式：YYYY-MM-DD，可为空表示永久有效
     */
    @Column(value = "expiry_date")
    private LocalDate expiryDate;

    /**
     * 是否启用
     * 0=禁用，1=启用
     */
    @NotNull(message = "启用状态不能为空")
    @Column(value = "is_enabled")
    private Integer isEnabled;

    /**
     * 锁定计数器
     * 记录有多少个任务正在使用该周期配置
     * 锁定时禁止修改关键字段
     */
    @Column(value = "lock_count")
    private Integer lockCount;

    /**
     * 备注信息
     */
    @Size(max = 500, message = "备注长度不能超过500个字符")
    @Column(value = "remark")
    private String remark;

    /**
     * 租户ID（多租户隔离）
     * 通过MyBatis-Flex TenantPlugin自动处理
     */
    @Column(value = "tenant_id")
    private Long tenantId;

    /**
     * 版本号（乐观锁）
     * 用于并发控制
     */
    @Column(value = "version")
    private Integer version;

    /**
     * 删除标记
     * 0=未删除（默认），1=已删除
     * 删除时间和删除人通过 update_time 和 update_by 记录
     */
    @Column(value = "is_deleted")
    private Integer isDeleted;
}
