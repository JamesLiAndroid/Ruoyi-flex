package com.ruoyi.inspection.domain.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 任务巡查项目视图对象
 * 用于在任务巡检点中显示巡查项目信息
 *
 * @author James (Developer Agent)
 * @date 2025-11-24
 */
@Data
public class TaskItemVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 巡查项目ID
     */
    private Long itemId;

    /**
     * 项目名称
     */
    private String itemName;

    /**
     * 项目类型（status=状态型，numeric=数值型，text=文本型）
     */
    private String itemType;

    /**
     * 项目类型标签
     */
    private String itemTypeLabel;

    /**
     * 顺序号
     */
    private Integer orderNum;

    /**
     * 默认值
     */
    private String defaultValue;

    /**
     * 可选项（JSON字符串，状态型使用）
     */
    private String options;

    /**
     * 最小值（数值型使用）
     */
    private BigDecimal minValue;

    /**
     * 最大值（数值型使用）
     */
    private BigDecimal maxValue;

    /**
     * 单位（数值型使用）
     */
    private String unit;

    /**
     * 小数位数（数值型使用）
     */
    private Integer decimalPlaces;

    /**
     * 操作描述
     */
    private String description;
}
