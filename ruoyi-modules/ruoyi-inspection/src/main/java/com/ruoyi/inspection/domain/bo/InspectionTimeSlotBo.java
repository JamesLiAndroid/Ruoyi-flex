package com.ruoyi.inspection.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import com.mybatisflex.annotation.Column;
import com.ruoyi.inspection.domain.InspectionTimeSlot;
import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 时段信息业务对象
 *
 * 用于接收前端传来的时段信息数据，支持新增和修改操作。
 * 包含数据校验注解，确保数据合法性。
 *
 * @author James (Developer Agent)
 * @date 2025-11-13
 */
@Data
@AutoMapper(target = InspectionTimeSlot.class)  // 自动生成映射器（双向转换）
public class InspectionTimeSlotBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 时段信息ID
     * 新增时不需要，修改时必须提供
     */
    @NotNull(message = "时段信息ID不能为空", groups = {EditGroup.class})
    @Column(value = "slot_id")
    private Long slotId;

    /**
     * 所属时段定义ID
     * 必填字段，关联时段定义
     */
    @NotNull(message = "所属时段定义不能为空", groups = {AddGroup.class, EditGroup.class})
    @Column(value = "period_id")
    private Long periodId;

    /**
     * 开始时间（HH:mm格式）
     * 必填字段，格式必须为HH:mm
     */
    @NotBlank(message = "开始时间不能为空", groups = {AddGroup.class, EditGroup.class})
    @Size(min = 5, max = 5, message = "开始时间格式必须为HH:mm")
    @Column(value = "start_time")
    private String startTime;

    /**
     * 结束时间（HH:mm格式）
     * 必填字段，格式必须为HH:mm
     */
    @NotBlank(message = "结束时间不能为空", groups = {AddGroup.class, EditGroup.class})
    @Size(min = 5, max = 5, message = "结束时间格式必须为HH:mm")
    @Column(value = "end_time")
    private String endTime;

    /**
     * 顺序号
     * 必填字段，同一时段定义内唯一
     */
    @NotNull(message = "顺序号不能为空", groups = {AddGroup.class, EditGroup.class})
    @Column(value = "order_num")
    private Integer orderNum;

    /**
     * 是否跨天
     * 必填字段，0=不跨天，1=跨天
     */
    @NotNull(message = "是否跨天不能为空", groups = {AddGroup.class, EditGroup.class})
    @Column(value = "is_cross_day")
    private Integer isCrossDay;

    /**
     * 版本号（乐观锁）
     * 修改时必须提供，用于并发控制
     */
    @NotNull(message = "版本号不能为空", groups = {EditGroup.class})
    @Column(value = "version")
    private Integer version;
}