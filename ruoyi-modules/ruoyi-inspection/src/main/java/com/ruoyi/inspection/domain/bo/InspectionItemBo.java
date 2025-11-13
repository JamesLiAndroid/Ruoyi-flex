package com.ruoyi.inspection.domain.bo;

import com.ruoyi.common.orm.core.domain.BaseEntity;
import com.ruoyi.inspection.domain.InspectionItem;
import com.ruoyi.inspection.domain.vo.InspectionItemOption;
import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.List;

/**
 * 巡查项目业务对象
 *
 * @author James (Developer Agent)
 * @date 2025-11-12
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = InspectionItem.class, reverseConvertGenerate = false)
public class InspectionItemBo extends BaseEntity {

    /**
     * 巡查项目ID（主键，更新时必填）
     */
    private Long itemId;

    /**
     * 关联巡检点ID
     */
    @NotNull(message = "关联巡检点不能为空")
    private Long pointId;

    /**
     * 项目名称（同一点位内唯一）
     */
    @NotBlank(message = "项目名称不能为空")
    @Size(max = 100, message = "项目名称长度不能超过100个字符")
    private String itemName;

    /**
     * 项目类型（status=状态型，numeric=数值型，text=文本型）
     */
    @NotBlank(message = "项目类型不能为空")
    @Pattern(regexp = "^(status|numeric|text)$", message = "项目类型必须为status、numeric或text")
    private String itemType;

    /**
     * 顺序号（决定APP中显示顺序，同一点位内唯一）
     * 如果不填写，系统自动生成（最大顺序号+1）
     */
    @Min(value = 1, message = "顺序号必须大于0")
    private Integer orderNum;

    /**
     * 默认值（通用字段）
     */
    @Size(max = 500, message = "默认值长度不能超过500个字符")
    private String defaultValue;

    /**
     * 可选项列表（状态型使用，前端传入）
     * 至少2个，最多10个
     */
    private List<InspectionItemOption> options;

    /**
     * 最小值（数值型使用）
     */
    private BigDecimal minValue;

    /**
     * 最大值（数值型使用）
     */
    private BigDecimal maxValue;

    /**
     * 单位（数值型使用，如℃、MPa、mm）
     */
    @Size(max = 20, message = "单位长度不能超过20个字符")
    private String unit;

    /**
     * 小数位数（数值型使用，0-4，默认2）
     */
    @Min(value = 0, message = "小数位数不能小于0")
    @Max(value = 4, message = "小数位数不能大于4")
    private Integer decimalPlaces;

    /**
     * 操作描述（提示巡检员如何操作）
     */
    @Size(max = 200, message = "操作描述长度不能超过200个字符")
    private String description;

}
