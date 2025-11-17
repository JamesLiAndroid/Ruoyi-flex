package com.ruoyi.inspection.domain.vo;

import lombok.Data;
import java.io.Serializable;
import java.util.List;

/**
 * 周期预览列表项对象
 *
 * 表示单次预览执行日期的详细信息
 *
 * @author James (Developer Agent)
 * @date 2025-11-17
 */
@Data
public class PreviewItemVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 序号
     */
    private Integer sequence;

    /**
     * 执行日期 (yyyy-MM-dd)
     */
    private String executionDate;

    /**
     * 星期几（中文）
     * 例如：周一、周二、...、周日
     */
    private String weekday;

    /**
     * 是否周末
     * true = 周六或周日
     * false = 工作日
     */
    private Boolean isWeekend;

    /**
     * 时段信息列表
     */
    private List<TimeSlotInfoVo> timeSlots;
}
