package com.ruoyi.inspection.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.mybatisflex.annotation.Column;
import com.ruoyi.inspection.domain.InspectionItem;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 巡查项目视图对象
 *
 * @author James (Developer Agent)
 * @date 2025-11-12
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = InspectionItem.class)
public class InspectionItemVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 巡查项目ID（主键）
     */
    @ExcelProperty(value = "项目ID")
    private Long itemId;

    /**
     * 关联巡检点ID
     */
    @ExcelProperty(value = "巡检点ID")
    private Long pointId;

    /**
     * 项目名称（同一点位内唯一）
     */
    @ExcelProperty(value = "项目名称")
    private String itemName;

    /**
     * 项目类型（status=状态型，numeric=数值型，text=文本型）
     */
    @ExcelProperty(value = "项目类型")
    private String itemType;

    /**
     * 项目类型标签（中文显示）
     */
    @Column(ignore = true)
    private String itemTypeLabel;

    /**
     * 顺序号（决定APP中显示顺序，同一点位内唯一）
     */
    @ExcelProperty(value = "顺序号")
    private Integer orderNum;

    /**
     * 默认值（通用字段）
     */
    @ExcelProperty(value = "默认值")
    private String defaultValue;

    /**
     * 可选项列表（状态型使用，前端显示）
     */
    @Column(ignore = true)
    private List<InspectionItemOption> options;

    /**
     * 最小值（数值型使用）
     */
    @ExcelProperty(value = "最小值")
    private BigDecimal minValue;

    /**
     * 最大值（数值型使用）
     */
    @ExcelProperty(value = "最大值")
    private BigDecimal maxValue;

    /**
     * 单位（数值型使用）
     */
    @ExcelProperty(value = "单位")
    private String unit;

    /**
     * 小数位数（数值型使用）
     */
    @ExcelProperty(value = "小数位数")
    private Integer decimalPlaces;

    /**
     * 操作描述（提示巡检员如何操作）
     */
    @ExcelProperty(value = "操作描述")
    private String description;

    /**
     * 配置详情显示（根据类型生成）
     * 状态型：显示"可选项：正常/异常/待修"
     * 数值型：显示"范围：60.0-80.0℃"
     * 文本型：显示"-"
     */
    @Column(ignore = true)
    private String configDisplay;

    /**
     * 乐观锁版本号
     */
    @ExcelProperty(value = "版本号")
    private Integer version;

    /**
     * 创建时间
     */
    @ExcelProperty(value = "创建时间")
    private Date createTime;

    /**
     * 更新时间
     */
    @ExcelProperty(value = "更新时间")
    private Date updateTime;

}
