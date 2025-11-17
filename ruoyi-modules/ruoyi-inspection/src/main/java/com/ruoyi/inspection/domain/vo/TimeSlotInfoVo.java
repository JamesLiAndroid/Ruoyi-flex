package com.ruoyi.inspection.domain.vo;

import lombok.Data;
import java.io.Serializable;

/**
 * 时段信息对象
 *
 * 用于预览中显示时段的时间范围
 *
 * @author James (Developer Agent)
 * @date 2025-11-17
 */
@Data
public class TimeSlotInfoVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 时段名称（可选）
     * 例如：早班、中班、晚班
     */
    private String slotName;

    /**
     * 时间范围
     * 格式：HH:mm-HH:mm
     * 例如：08:00-16:00
     */
    private String timeRange;

    /**
     * 是否跨天
     * true = 跨天时段（如16:00-02:00）
     * false = 不跨天
     */
    private Boolean isCrossDay;

    /**
     * 排序号
     */
    private Integer orderNum;
}
