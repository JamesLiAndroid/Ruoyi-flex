package com.ruoyi.inspection.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import com.mybatisflex.annotation.Column;
import com.ruoyi.inspection.domain.InspectionTimePeriod;
import com.ruoyi.common.core.annotation.Excel;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 时段定义视图对象
 *
 * 用于返回给前端的时段定义数据，包含：
 * - 基本信息（时段定义字段）
 * - 统计信息（时段信息数量）
 * - 关联数据（时段信息列表）
 * - 显示标签（数据字典转换）
 *
 * @author James (Developer Agent)
 * @date 2025-11-13
 */
@Data
@AutoMapper(target = InspectionTimePeriod.class)  // 自动生成映射器（双向转换）
public class InspectionTimePeriodVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 时段定义ID
     */
    @Column(value = "period_id")
    private Long periodId;

    /**
     * 时段名称
     */
    @Excel(name = "时段名称")
    @Column(value = "period_name")
    private String periodName;

    /**
     * 时段类别（数据字典值）
     * 示例：THREE_SHIFT、TWO_SHIFT、FULL_DAY、SINGLE_SHIFT
     */
    @Column(value = "period_category")
    private String periodCategory;

    /**
     * 时段类别标签（用于前端显示）
     * 通过数据字典转换得到，如："三班倒"、"两班倒"
     */
    @Excel(name = "时段类别")
    private String periodCategoryLabel;

    /**
     * 时段信息数量
     * 统计当前时段定义下的时段信息数量
     */
    @Excel(name = "时段信息数量")
    private Integer slotCount;

    /**
     * 备注
     */
    @Excel(name = "备注")
    @Column(value = "remark")
    private String remark;

    /**
     * 版本号（乐观锁）
     */
    @Column(value = "version")
    private Integer version;

    /**
     * 创建时间
     */
    @Excel(name = "创建时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @Column(value = "create_time")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @Excel(name = "更新时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @Column(value = "update_time")
    private LocalDateTime updateTime;

    /**
     * 时段信息列表
     * 当前时段定义下的所有时段信息（按需加载）
     */
    private List<InspectionTimeSlotVo> slots;

    /**
     * 构造函数
     */
    public InspectionTimePeriodVo() {
        this.slotCount = 0;
    }

    /**
     * 全参构造函数
     */
    public InspectionTimePeriodVo(Long periodId, String periodName, String periodCategory,
                                  String periodCategoryLabel, String remark, Integer version,
                                  LocalDateTime createTime, LocalDateTime updateTime) {
        this.periodId = periodId;
        this.periodName = periodName;
        this.periodCategory = periodCategory;
        this.periodCategoryLabel = periodCategoryLabel;
        this.remark = remark;
        this.version = version;
        this.createTime = createTime;
        this.updateTime = updateTime;
        this.slotCount = 0;
    }

    /**
     * 设置时段信息数量
     */
    public void setSlotCount(Integer slotCount) {
        this.slotCount = slotCount != null ? slotCount : 0;
    }

    /**
     * 获取时段信息数量
     */
    public Integer getSlotCount() {
        return slotCount != null ? slotCount : 0;
    }

    /**
     * 添加时段信息
     */
    public void addSlot(InspectionTimeSlotVo slot) {
        if (this.slots == null) {
            this.slots = new java.util.ArrayList<>();
        }
        this.slots.add(slot);
        this.slotCount = this.slots.size();
    }

    /**
     * 移除时段信息
     */
    public void removeSlot(InspectionTimeSlotVo slot) {
        if (this.slots != null) {
            this.slots.remove(slot);
            this.slotCount = this.slots.size();
        }
    }

    /**
     * 清空时段信息
     */
    public void clearSlots() {
        if (this.slots != null) {
            this.slots.clear();
        }
        this.slotCount = 0;
    }

    /**
     * 是否包含时段信息
     */
    public boolean hasSlots() {
        return this.slots != null && !this.slots.isEmpty();
    }

    /**
     * 获取时段信息数量（安全方法）
     */
    public int getSafeSlotCount() {
        return this.slots != null ? this.slots.size() : 0;
    }
}