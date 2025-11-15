package com.ruoyi.inspection.domain.bo;

import com.ruoyi.common.core.validate.AddGroup;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 批量生成时段信息业务对象
 *
 * 用于接收前端传来的批量生成参数，支持预览和保存操作。
 * 包含数据校验注解，确保参数合法性。
 *
 * @author James (Developer Agent)
 * @date 2025-11-13
 */
@Data
public class BatchGenerateSlotBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 时段定义ID
     * 必填字段，指定为哪个时段定义生成时段信息
     */
    @NotNull(message = "时段定义ID不能为空", groups = {AddGroup.class})
    private Long periodId;

    /**
     * 开始日期（YYYY-MM-DD格式）
     * 必填字段，用于计算跨天逻辑
     */
    @NotBlank(message = "开始日期不能为空", groups = {AddGroup.class})
    private String startDate;

    /**
     * 开始时间（HH:mm格式）
     * 必填字段，第一个时段的开始时间
     */
    @NotBlank(message = "开始时间不能为空", groups = {AddGroup.class})
    private String startTime;

    /**
     * 执行间隔（分钟）
     * 必填字段，必须为正整数
     */
    @NotNull(message = "执行间隔不能为空", groups = {AddGroup.class})
    @Positive(message = "执行间隔必须为正整数")
    private Integer intervalMinutes;

    /**
     * 执行次数
     * 必填字段，必须为正整数
     */
    @NotNull(message = "执行次数不能为空", groups = {AddGroup.class})
    @Positive(message = "执行次数必须为正整数")
    private Integer count;

    /**
     * 预览模式标识
     * true=预览模式（只返回预览列表，不保存）
     * false=保存模式（保存生成的时段信息）
     */
    private Boolean preview = true;

    /**
     * 构造函数
     */
    public BatchGenerateSlotBo() {
        this.preview = true;
    }

    /**
     * 全参构造函数
     */
    public BatchGenerateSlotBo(Long periodId, String startDate, String startTime, Integer intervalMinutes, Integer count) {
        this.periodId = periodId;
        this.startDate = startDate;
        this.startTime = startTime;
        this.intervalMinutes = intervalMinutes;
        this.count = count;
        this.preview = true;
    }

    /**
     * 获取预览模式
     */
    public Boolean getPreview() {
        return preview != null ? preview : true;
    }

    /**
     * 设置预览模式
     */
    public void setPreview(Boolean preview) {
        this.preview = preview != null ? preview : true;
    }

    /**
     * 是否预览模式
     */
    public boolean isPreview() {
        return getPreview();
    }

    /**
     * 是否保存模式
     */
    public boolean isSave() {
        return !getPreview();
    }
}

/**
 * 批量生成时段信息结果对象
 * 用于返回批量生成的结果（预览或保存）
 */
@Data
class BatchGenerateResultBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 生成的时段信息列表
     */
    private List<InspectionTimeSlotBo> slots;

    /**
     * 跨天时段数量
     */
    private Integer crossDayCount;

    /**
     * 总时段数量
     */
    private Integer totalCount;

    /**
     * 成功标识
     */
    private Boolean success;

    /**
     * 消息
     */
    private String message;

    /**
     * 构造函数
     */
    public BatchGenerateResultBo() {
        this.success = true;
        this.crossDayCount = 0;
        this.totalCount = 0;
    }

    /**
     * 成功结果
     */
    public static BatchGenerateResultBo success(List<InspectionTimeSlotBo> slots, String message) {
        BatchGenerateResultBo result = new BatchGenerateResultBo();
        result.setSlots(slots);
        result.setMessage(message);
        result.setSuccess(true);

        if (slots != null) {
            result.setTotalCount(slots.size());
            result.setCrossDayCount((int) slots.stream()
                .filter(slot -> slot.getIsCrossDay() != null && slot.getIsCrossDay() == 1)
                .count());
        }

        return result;
    }

    /**
     * 失败结果
     */
    public static BatchGenerateResultBo fail(String message) {
        BatchGenerateResultBo result = new BatchGenerateResultBo();
        result.setMessage(message);
        result.setSuccess(false);
        return result;
    }
}
