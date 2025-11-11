package com.ruoyi.inspection.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.mybatisflex.annotation.Column;
import com.ruoyi.common.excel.annotation.ExcelDictFormat;
import com.ruoyi.common.excel.convert.ExcelDictConvert;
import com.ruoyi.inspection.domain.InspectionPoint;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 巡检点位视图对象
 *
 * @author James (Developer Agent)
 * @date 2025-11-10
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = InspectionPoint.class)
public class InspectionPointVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 点位ID（主键）
     */
    @ExcelProperty(value = "点位ID")
    private Long pointId;

    /**
     * 点位编号（同一租户、同一部门内唯一）
     */
    @ExcelProperty(value = "点位编号")
    private String pointCode;

    /**
     * 点位名称
     */
    @ExcelProperty(value = "点位名称")
    private String pointName;

    /**
     * 卡ID（同一租户内唯一，用于NFC签到）
     */
    @ExcelProperty(value = "卡ID")
    private String cardId;

    /**
     * 卡编号（可选）
     */
    @ExcelProperty(value = "卡编号")
    private String cardCode;

    /**
     * 经度（WGS84坐标系，范围:-180.0~180.0）
     */
    @ExcelProperty(value = "经度")
    private BigDecimal longitude;

    /**
     * 纬度（WGS84坐标系，范围:-90.0~90.0）
     */
    @ExcelProperty(value = "纬度")
    private BigDecimal latitude;

    /**
     * 所属部门ID
     */
    private Long deptId;

    /**
     * 所属部门名称（非数据库字段，用于查询结果展示）
     */
    @ExcelProperty(value = "所属部门")
    @Column(ignore = true)
    private String deptName;

    /**
     * 所在区域
     */
    @ExcelProperty(value = "所在区域")
    private String region;

    /**
     * 安装位置
     */
    @ExcelProperty(value = "安装位置")
    private String location;

    /**
     * 备注信息
     */
    @ExcelProperty(value = "备注")
    private String remark;

    /**
     * 配置锁定计数（有未完成任务时 > 0，锁定不可修改）
     */
    @ExcelProperty(value = "锁定计数")
    private Integer lockCount;

    /**
     * 状态（0=正常 1=停用）
     */
    @ExcelProperty(value = "状态", converter = ExcelDictConvert.class)
    @ExcelDictFormat(dictType = "sys_normal_disable")
    private String status;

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

    /**
     * 创建人
     */
    private Long createBy;

    /**
     * 更新人
     */
    private Long updateBy;

}
