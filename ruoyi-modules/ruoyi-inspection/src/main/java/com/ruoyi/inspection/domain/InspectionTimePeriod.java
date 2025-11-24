package com.ruoyi.inspection.domain;

import java.io.Serial;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import com.mybatisflex.annotation.Column;
import com.ruoyi.common.orm.core.domain.BaseEntity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 时段定义实体类
 *
 * 用于定义巡检时段的基本信息，支持多种时段类别：
 * - 三班倒（THREE_SHIFT）：建议3个时段
 * - 两班倒（TWO_SHIFT）：建议2个时段
 * - 24小时（FULL_DAY）：建议12或24个时段
 * - 单班（SINGLE_SHIFT）：建议1个时段
 *
 * 特性：
 * - 多租户隔离（@TenantId）
 * - 乐观锁并发控制（@Version）
 * - 软删除支持（deleted字段）
 *
 * @author James (Developer Agent)
 * @date 2025-11-13
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Table(value = "inspection_time_period")
public class InspectionTimePeriod extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 时段定义ID（主键）
     */
    @Id(keyType = KeyType.Auto)
    private Long periodId;

    /**
     * 时段名称
     * 示例：早中晚三班、24小时值班、白夜班
     */
    @NotBlank(message = "时段名称不能为空")
    @Size(max = 50, message = "时段名称长度不能超过50个字符")
    @Column(value = "period_name")
    private String periodName;

    /**
     * 时段类别
     * 数据字典值：THREE_SHIFT、TWO_SHIFT、FULL_DAY、SINGLE_SHIFT
     */
    @NotBlank(message = "时段类别不能为空")
    @Size(max = 50, message = "时段类别长度不能超过50个字符")
    @Column(value = "period_category")
    private String periodCategory;

    /**
     * 备注
     * 可选字段，用于补充说明
     */
    @Size(max = 500, message = "备注长度不能超过500个字符")
    @Column(value = "remark")
    private String remark;

    /**
     * 版本号（乐观锁）
     * 用于并发控制
     */
    @Column(value = "version")
    private Integer version;

    /**
     * 锁定计数器
     * 记录有多少条路线正在使用该时段配置
     */
    @Column(value = "lock_count")
    private Integer lockCount;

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