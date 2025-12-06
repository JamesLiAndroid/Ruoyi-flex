package com.ruoyi.inspection.domain;

import java.io.Serial;
import java.time.LocalDateTime;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import com.mybatisflex.annotation.Column;
import com.ruoyi.common.orm.core.domain.BaseEntity;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 巡查项目结果实体类
 *
 * 存储每个巡查项目的实际填写结果
 * 支持状态型、数值型、文本型三种项目类型
 *
 * @author James (Developer Agent)
 * @date 2025-11-26
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Table(value = "inspection_item_result")
public class InspectionItemResult extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 结果ID（主键）
     */
    @Id(keyType = KeyType.Auto)
    private Long resultId;

    /**
     * 记录ID（逻辑外键，关联inspection_record表）
     */
    @NotNull(message = "记录ID不能为空")
    private Long recordId;

    /**
     * 项目ID（逻辑外键，关联inspection_item表）
     */
    @NotNull(message = "项目ID不能为空")
    private Long itemId;

    /**
     * 项目名称（冗余存储，避免关联查询）
     */
    @NotBlank(message = "项目名称不能为空")
    @Size(max = 100, message = "项目名称长度不能超过100个字符")
    private String itemName;

    /**
     * 项目类型（status=状态型/numeric=数值型/text=文本型）
     */
    @NotBlank(message = "项目类型不能为空")
    @Pattern(regexp = "^(status|numeric|text)$", message = "项目类型必须为status、numeric或text")
    private String itemType;

    /**
     * 实际填写值
     */
    @NotBlank(message = "填写值不能为空")
    @Size(max = 200, message = "填写值长度不能超过200个字符")
    private String actualValue;

    /**
     * 是否异常（0=否 1=是）
     */
    private Integer isAbnormal;

    /**
     * 异常说明
     */
    @Size(max = 500, message = "异常说明长度不能超过500个字符")
    private String abnormalRemark;

    /**
     * 同步状态（PENDING/SYNCED/FAILED）
     */
    @Size(max = 20, message = "同步状态长度不能超过20个字符")
    private String syncStatus;

    /**
     * 同步时间戳
     */
    private LocalDateTime syncTime;

}
