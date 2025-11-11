package com.ruoyi.inspection.domain.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 巡检点位Excel导入导出DTO
 *
 * @author James (Developer Agent)
 * @date 2025-11-11
 */
@Data
public class InspectionPointExcelDto implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 巡检点编号（必填）
     */
    @ExcelProperty(value = "巡检点编号*", index = 0)
    @NotBlank(message = "巡检点编号不能为空")
    @Size(max = 50, message = "巡检点编号长度不能超过50个字符")
    private String pointCode;

    /**
     * 巡检点名称（必填）
     */
    @ExcelProperty(value = "巡检点名称*", index = 1)
    @NotBlank(message = "巡检点名称不能为空")
    @Size(max = 100, message = "巡检点名称长度不能超过100个字符")
    private String pointName;

    /**
     * 卡ID（必填，8-16位十六进制字符）
     */
    @ExcelProperty(value = "卡ID*", index = 2)
    @NotBlank(message = "卡ID不能为空")
    @Pattern(regexp = "^[A-F0-9]{8,16}$", message = "卡ID格式错误，必须为8-16位十六进制字符（A-F和0-9）")
    private String cardId;

    /**
     * 卡编号（选填）
     */
    @ExcelProperty(value = "卡编号", index = 3)
    @Size(max = 50, message = "卡编号长度不能超过50个字符")
    private String cardCode;

    /**
     * 所属部门（必填，填写部门名称，如：生产部/车间A）
     */
    @ExcelProperty(value = "所属部门*", index = 4)
    @NotBlank(message = "所属部门不能为空")
    private String deptName;

    /**
     * 经度（选填，-180.0~180.0）
     */
    @ExcelProperty(value = "经度", index = 5)
    private BigDecimal longitude;

    /**
     * 纬度（选填，-90.0~90.0）
     */
    @ExcelProperty(value = "纬度", index = 6)
    private BigDecimal latitude;

    /**
     * 所在区域（选填）
     */
    @ExcelProperty(value = "所在区域", index = 7)
    @Size(max = 100, message = "所在区域长度不能超过100个字符")
    private String region;

    /**
     * 安装位置（选填）
     */
    @ExcelProperty(value = "安装位置", index = 8)
    @Size(max = 200, message = "安装位置长度不能超过200个字符")
    private String location;

    /**
     * 备注信息（选填）
     */
    @ExcelProperty(value = "备注信息", index = 9)
    @Size(max = 500, message = "备注信息长度不能超过500个字符")
    private String remark;

}
