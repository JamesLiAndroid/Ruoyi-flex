package com.ruoyi.inspection.domain;

import java.io.Serial;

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
 * 时段信息实体类
 *
 * 用于定义具体的时间段信息，支持跨天时段：
 * - 不跨天时段：end_time > start_time（如：08:00-16:00）
 * - 跨天时段：end_time <= start_time（如：22:00-06:00，表示次日）
 *
 * 特性：
 * - 多租户隔离（@TenantId）
 * - 乐观锁并发控制（@Version）
 * - 软删除支持（deleted字段）
 * - 顺序号唯一性约束（同一时段定义内）
 *
 * @author James (Developer Agent)
 * @date 2025-11-13
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Table(value = "inspection_time_slot")
public class InspectionTimeSlot extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 时段信息ID（主键）
     */
    @Id(keyType = KeyType.Auto)
    private Long slotId;

    /**
     * 所属时段定义ID（逻辑外键）
     * 关联inspection_time_period表的period_id
     */
    @NotNull(message = "所属时段定义不能为空")
    @Column(value = "period_id")
    private Long periodId;

    /**
     * 开始时间（HH:mm格式）
     * 示例：08:00、22:00
     */
    @NotBlank(message = "开始时间不能为空")
    @Size(min = 5, max = 5, message = "开始时间格式必须为HH:mm")
    @Column(value = "start_time")
    private String startTime;

    /**
     * 结束时间（HH:mm格式）
     * 示例：16:00、06:00（跨天时段）
     */
    @NotBlank(message = "结束时间不能为空")
    @Size(min = 5, max = 5, message = "结束时间格式必须为HH:mm")
    @Column(value = "end_time")
    private String endTime;

    /**
     * 顺序号
     * 同一时段定义内唯一，决定任务生成时的执行顺序
     */
    @NotNull(message = "顺序号不能为空")
    @Column(value = "order_num")
    private Integer orderNum;

    /**
     * 是否跨天
     * 0=不跨天（默认），1=跨天
     * 如：22:00-06:00 表示 22:00到次日06:00
     */
    @NotNull(message = "是否跨天不能为空")
    @Column(value = "is_cross_day")
    private Integer isCrossDay;

    /**
     * 版本号（乐观锁）
     * 用于并发控制
     */
    @Column(value = "version")
    private Integer version;

    /**
     * 删除标记
     * 0=未删除（默认），1=已删除
     */
    @Column(value = "deleted")
    private Integer deleted;

    /**
     * 租户ID（多租户隔离）
     * 通过MyBatis-Flex TenantPlugin自动处理
     */
    @Column(value = "tenant_id")
    private Long tenantId;
}
