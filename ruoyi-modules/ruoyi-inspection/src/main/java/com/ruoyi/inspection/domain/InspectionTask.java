package com.ruoyi.inspection.domain;

import java.io.Serial;
import java.time.LocalDate;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import com.mybatisflex.annotation.Column;
import com.ruoyi.common.orm.core.domain.BaseEntity;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 巡检任务实体类
 *
 * @author James (Developer Agent)
 * @date 2025-11-21
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Table(value = "inspection_task")
public class InspectionTask extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 任务ID（主键）
     */
    @Id(keyType = KeyType.Auto)
    private Long taskId;

    /**
     * 租户ID（多租户隔离）
     * 通过MyBatis-Flex TenantPlugin自动处理
     */
    @Column(value = "tenant_id")
    private Long tenantId;

    /**
     * 所属部门ID
     */
    @NotNull(message = "所属部门不能为空")
    @Column(value = "dept_id")
    private Long deptId;

    /**
     * 关联路线ID
     */
    @NotNull(message = "关联路线不能为空")
    @Column(value = "route_id")
    private Long routeId;

    /**
     * 关联周期ID
     */
    @NotNull(message = "关联周期不能为空")
    @Column(value = "cycle_id")
    private Long cycleId;

    /**
     * 关联时段ID
     */
    @NotNull(message = "关联时段不能为空")
    @Column(value = "period_id")
    private Long periodId;

    /**
     * 任务日期
     */
    @NotNull(message = "任务日期不能为空")
    @Column(value = "task_date")
    private LocalDate taskDate;

    /**
     * 周期配置快照（JSON字符串）
     * 包含：cycleType、configJson、cycleName、effectiveDate、expiryDate
     */
    @NotNull(message = "周期快照不能为空")
    @Column(value = "cycle_snapshot")
    private String cycleSnapshot;

    /**
     * 时段配置快照（JSON字符串）
     * 包含：periodName、periodInfoJson
     */
    @NotNull(message = "时段快照不能为空")
    @Column(value = "period_snapshot")
    private String periodSnapshot;

    /**
     * 任务状态
     * NOT_STARTED=未开始, IN_PROGRESS=进行中, COMPLETED=已完成, CANCELLED=已取消
     */
    @NotNull(message = "任务状态不能为空")
    @Column(value = "status")
    private String status;

    /**
     * 乐观锁版本号（并发控制）
     */
    @Column(value = "version")
    private Integer version;

    /**
     * 删除标记
     * 0=未删除（默认），1=已删除
     */
    @Column(value = "is_deleted")
    private Integer isDeleted;
}
