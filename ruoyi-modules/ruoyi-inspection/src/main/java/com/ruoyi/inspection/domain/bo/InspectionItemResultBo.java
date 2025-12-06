package com.ruoyi.inspection.domain.bo;

import com.ruoyi.common.orm.core.domain.BaseEntity;
import com.ruoyi.inspection.domain.InspectionItemResult;
import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 巡查项目结果业务对象
 *
 * @author James (Developer Agent)
 * @date 2025-11-26
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = InspectionItemResult.class, reverseConvertGenerate = false)
public class InspectionItemResultBo extends BaseEntity {

    /**
     * 结果ID（主键，更新时必填）
     */
    private Long resultId;

    /**
     * 记录ID
     */
    @NotNull(message = "记录ID不能为空")
    private Long recordId;

    /**
     * 项目ID
     */
    @NotNull(message = "项目ID不能为空")
    private Long itemId;

    /**
     * 项目名称（冗余存储）
     */
    @NotBlank(message = "项目名称不能为空")
    @Size(max = 100, message = "项目名称长度不能超过100个字符")
    private String itemName;

    /**
     * 项目类型（status/numeric/text）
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
    private String syncStatus;

}
