package com.ruoyi.inspection.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 批量生成预览视图对象
 * 用于返回批量生成的预览结果
 *
 * @author James (Developer Agent)
 * @date 2025-11-13
 */
@Data
public class TimeSlotPreviewVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 顺序号
     */
    private Integer orderNum;

    /**
     * 开始日期时间（YYYY-MM-DD HH:mm）
     * 用于预览显示，包含日期信息
     */
    private String startDateTime;

    /**
     * 结束日期时间（YYYY-MM-DD HH:mm）
     * 用于预览显示，包含日期信息
     */
    private String endDateTime;

    /**
     * 开始时间（HH:mm）
     * 实际保存到数据库的时间格式
     */
    private String startTime;

    /**
     * 结束时间（HH:mm）
     * 实际保存到数据库的时间格式
     */
    private String endTime;

    /**
     * 是否跨天（0/1）
     */
    private Integer isCrossDay;

    /**
     * 是否跨天标签
     */
    private String isCrossDayLabel;

    /**
     * 构造函数
     */
    public TimeSlotPreviewVo() {
    }

    /**
     * 全参构造函数
     */
    public TimeSlotPreviewVo(Integer orderNum, String startDateTime, String endDateTime,
                          String startTime, String endTime, Integer isCrossDay) {
        this.orderNum = orderNum;
        this.startDateTime = startDateTime;
        this.endDateTime = endDateTime;
        this.startTime = startTime;
        this.endTime = endTime;
        this.isCrossDay = isCrossDay;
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
     * 获取是否跨天标签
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
     * 获取时段范围描述
     */
    public String getTimeRange() {
        if (this.startTime != null && this.endTime != null) {
            return this.startTime + "-" + this.endTime;
        }
        return "";
    }

    /**
     * 获取完整的时段描述
     */
    public String getFullDescription() {
        String range = getTimeRange();
        if (isCrossDay()) {
            return range + "（跨天）";
        }
        return range;
    }
}
