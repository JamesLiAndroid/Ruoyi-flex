package com.ruoyi.inspection.domain;

import java.io.Serial;
import java.math.BigDecimal;
import java.util.List;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import com.mybatisflex.annotation.Column;
import com.ruoyi.common.orm.core.domain.BaseEntity;
import com.ruoyi.inspection.domain.vo.InspectionItemOption;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 巡查项目实体类
 *
 * 支持三种项目类型：
 * 1. 状态型(status): 多选一，可选项存储在options字段（JSON格式）
 * 2. 数值型(numeric): 数值输入，带范围校验（min_value、max_value）和单位
 * 3. 文本型(text): 自由文本输入
 *
 * @author James (Developer Agent)
 * @date 2025-11-12
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Table(value = "inspection_item")
public class InspectionItem extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 巡查项目ID（主键）
     */
    @Id(keyType = KeyType.Auto)
    private Long itemId;

    /**
     * 关联巡检点ID
     */
    @NotNull(message = "关联巡检点不能为空")
    @Column("point_id")
    private Long pointId;

    /**
     * 项目名称（同一点位内唯一）
     */
    @NotBlank(message = "项目名称不能为空")
    @Size(max = 100, message = "项目名称长度不能超过100个字符")
    @Column("item_name")
    private String itemName;

    /**
     * 项目类型（status=状态型，numeric=数值型，text=文本型）
     */
    @NotBlank(message = "项目类型不能为空")
    @Pattern(regexp = "^(status|numeric|text)$", message = "项目类型必须为status、numeric或text")
    @Column("item_type")
    private String itemType;

    /**
     * 顺序号（决定APP中显示顺序，同一点位内唯一）
     */
    @NotNull(message = "顺序号不能为空")
    @Min(value = 1, message = "顺序号必须大于0")
    @Column("order_num")
    private Integer orderNum;

    /**
     * 默认值（通用字段）
     */
    @Size(max = 500, message = "默认值长度不能超过500个字符")
    @Column("default_value")
    private String defaultValue;

    /**
     * 可选项（JSON字符串，状态型使用）
     * 存储格式：[{"name":"正常","order":1},{"name":"异常","order":2}]
     */
    @Column("options")
    private String optionsJson;

    /**
     * 可选项列表（临时字段，用于接收Bo映射，不存储到数据库）
     */
    @Column(ignore = true)
    private transient List<InspectionItemOption> options;

    /**
     * 最小值（数值型使用）
     */
    @Column("min_value")
    private BigDecimal minValue;

    /**
     * 最大值（数值型使用）
     */
    @Column("max_value")
    private BigDecimal maxValue;

    /**
     * 单位（数值型使用，如℃、MPa、mm）
     */
    @Size(max = 20, message = "单位长度不能超过20个字符")
    private String unit;

    /**
     * 小数位数（数值型使用，0-4）
     */
    @Min(value = 0, message = "小数位数不能小于0")
    @Max(value = 4, message = "小数位数不能大于4")
    @Column("decimal_places")
    private Integer decimalPlaces;

    /**
     * 操作描述（提示巡检员如何操作）
     */
    @Size(max = 200, message = "操作描述长度不能超过200个字符")
    private String description;

}
