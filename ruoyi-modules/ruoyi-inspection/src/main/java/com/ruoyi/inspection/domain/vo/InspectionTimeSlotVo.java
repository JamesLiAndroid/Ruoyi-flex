package com.ruoyi.inspection.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import com.mybatisflex.annotation.Column;
import com.ruoyi.inspection.domain.InspectionTimeSlot;
import com.ruoyi.common.core.annotation.Excel;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 时段信息视图对象
 *
 * 用于返回给前端的时段信息数据，包含：
 * - 基本信息（时段信息字段）
 * - 显示标签（是否跨天转换）
 * - 格式化时间（创建时间等）
 *
 * @author James (Developer Agent)
 * @date 2025-11-13
 */
@Data
@AutoMapper(target = InspectionTimeSlot.class)  // 自动生成映射器（双向转换）
public class InspectionTimeSlotVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 时段信息ID
     */
    @Column(value = "slot_id")
    private Long slotId;

    /**
     * 所属时段定义ID
     */
    @Column(value = "period_id")
    private Long periodId;

    /**
     * 开始时间（HH:mm格式）
     */
    @Excel(name = "开始时间", width = 20)
    @Column(value = "start_time")
    private String startTime;

    /**
     * 结束时间（HH:mm格式）
     */
    @Excel(name = "结束时间", width = 20)
    @Column(value = "end_time")
    private String endTime;

    /**
     * 顺序号
     * 决定任务生成时的执行顺序
     */
    @Excel(name = "顺序号", width = 15)
    @Column(value = "order_num")
    private Integer orderNum;

    /**
     * 是否跨天（0/1）
     */
    @Column(value = "is_cross_day")
    private Integer isCrossDay;

    /**
     * 是否跨天标签（用于前端显示）
     * 0=不跨天，显示"否"
     * 1=跨天，显示"是"（红色高亮）
     */
    @Excel(name = "是否跨天", width = 15, readConverterExp = "0=否,1=是")
    private String isCrossDayLabel;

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
     * 构造函数
     */
    public InspectionTimeSlotVo() {
    }

    /**
     * 全参构造函数
     */
    public InspectionTimeSlotVo(Long slotId, Long periodId, String startTime, String endTime,
                               Integer orderNum, Integer isCrossDay, Integer version,
                               LocalDateTime createTime, LocalDateTime updateTime) {
        this.slotId = slotId;
        this.periodId = periodId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.orderNum = orderNum;
        this.isCrossDay = isCrossDay;
        this.version = version;
        this.createTime = createTime;
        this.updateTime = updateTime;

        // 自动设置标签
        this.updateIsCrossDayLabel();
    }

    /**
     * 设置是否跨天，同时更新标签
     */
    public void setIsCrossDay(Integer isCrossDay) {
        this.isCrossDay = isCrossDay;
        this.updateIsCrossDayLabel();
    }

    /**
     * 更新是否跨天标签
     */
    private void updateIsCrossDayLabel() {
        if (this.isCrossDay != null) {
            this.isCrossDayLabel = this.isCrossDay == 1 ? "是" : "否";
        } else {
            this.isCrossDayLabel = "否";
        }
    }

    /**
     * 获取是否跨天标签（安全方法）
     */
    public String getIsCrossDayLabel() {
        if (this.isCrossDayLabel == null) {
            this.updateIsCrossDayLabel();
        }
        return this.isCrossDayLabel;
    }

    /**
     * 判断是否跨天时段
     */
    public boolean isCrossDay() {
        return this.isCrossDay != null && this.isCrossDay == 1;
    }

    /**
     * 判断是否为不跨天时段
     */
    public boolean isNotCrossDay() {
        return !isCrossDay();
    }

    /**
     * 获取时段描述（如：08:00-16:00）
     */
    public String getTimeRange() {
        if (this.startTime != null && this.endTime != null) {
            return this.startTime + "-" + this.endTime;
        }
        return "";
    }

    /**
     * 获取完整的时段描述（包含跨天标识）
     */
    public String getFullTimeRange() {
        String range = getTimeRange();
        if (isCrossDay()) {
            return range + "（跨天）";
        }
        return range;
    }

    /**
     * 复制对象（深拷贝）
     */
    public InspectionTimeSlotVo copy() {
        InspectionTimeSlotVo copy = new InspectionTimeSlotVo();
        copy.setSlotId(this.slotId);
        copy.setPeriodId(this.periodId);
        copy.setStartTime(this.startTime);
        copy.setEndTime(this.endTime);
        copy.setOrderNum(this.orderNum);
        copy.setIsCrossDay(this.isCrossDay);
        copy.setVersion(this.version);
        copy.setCreateTime(this.createTime);
        copy.setUpdateTime(this.updateTime);
        copy.isCrossDayLabel = this.isCrossDayLabel;
        return copy;
    }
}
