package com.ruoyi.inspection.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.ruoyi.inspection.domain.InspectionItemResult;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 巡查项目结果视图对象
 *
 * @author James (Developer Agent)
 * @date 2025-11-26
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = InspectionItemResult.class)
public class InspectionItemResultVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 结果ID
     */
    @ExcelProperty(value = "结果ID")
    private Long resultId;

    /**
     * 记录ID
     */
    @ExcelProperty(value = "记录ID")
    private Long recordId;

    /**
     * 项目ID
     */
    @ExcelProperty(value = "项目ID")
    private Long itemId;

    /**
     * 项目名称
     */
    @ExcelProperty(value = "项目名称")
    private String itemName;

    /**
     * 项目类型（status/numeric/text）
     */
    @ExcelProperty(value = "项目类型")
    private String itemType;

    /**
     * 实际填写值
     */
    @ExcelProperty(value = "填写值")
    private String actualValue;

    /**
     * 是否异常（0=否 1=是）
     */
    @ExcelProperty(value = "是否异常")
    private Integer isAbnormal;

    /**
     * 异常说明
     */
    @ExcelProperty(value = "异常说明")
    private String abnormalRemark;

    /**
     * 同步状态
     */
    @ExcelProperty(value = "同步状态")
    private String syncStatus;

    /**
     * 同步时间
     */
    private LocalDateTime syncTime;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

}
