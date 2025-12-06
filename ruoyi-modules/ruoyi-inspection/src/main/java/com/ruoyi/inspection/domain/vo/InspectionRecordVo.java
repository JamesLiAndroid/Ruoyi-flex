package com.ruoyi.inspection.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.ruoyi.inspection.domain.InspectionRecord;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 巡检记录视图对象
 *
 * @author James (Developer Agent)
 * @date 2025-11-26
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = InspectionRecord.class)
public class InspectionRecordVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 记录ID
     */
    @ExcelProperty(value = "记录ID")
    private Long recordId;

    /**
     * 任务ID
     */
    @ExcelProperty(value = "任务ID")
    private Long taskId;

    /**
     * 点位ID
     */
    @ExcelProperty(value = "点位ID")
    private Long pointId;

    /**
     * 巡检员ID
     */
    @ExcelProperty(value = "巡检员ID")
    private Long inspectorId;

    /**
     * 验证方式（NFC/QRCODE）
     */
    @ExcelProperty(value = "验证方式")
    private String verificationMethod;

    /**
     * NFC卡UID
     */
    @ExcelProperty(value = "NFC卡UID")
    private String nfcUid;

    /**
     * 二维码内容
     */
    private String qrcodeContent;

    /**
     * 巡检时间
     */
    @ExcelProperty(value = "巡检时间")
    private LocalDateTime inspectionTime;

    /**
     * 照片数量
     */
    @ExcelProperty(value = "照片数量")
    private Integer photoCount;

    /**
     * 照片路径列表（逗号分隔）
     */
    private String photoPaths;

    /**
     * 备注信息
     */
    @ExcelProperty(value = "备注")
    private String remark;

    /**
     * GPS经度
     */
    @ExcelProperty(value = "经度")
    private BigDecimal longitude;

    /**
     * GPS纬度
     */
    @ExcelProperty(value = "纬度")
    private BigDecimal latitude;

    /**
     * 巡检状态
     */
    @ExcelProperty(value = "巡检状态")
    private String status;

    /**
     * 跳检原因
     */
    @ExcelProperty(value = "跳检原因")
    private String skipReason;

    /**
     * 跳检备注
     */
    @ExcelProperty(value = "跳检备注")
    private String skipRemark;

    /**
     * 跳检时间
     */
    @ExcelProperty(value = "跳检时间")
    private LocalDateTime skipTime;

    /**
     * 上传状态
     */
    @ExcelProperty(value = "上传状态")
    private String uploadStatus;

    /**
     * 上传成功时间
     */
    @ExcelProperty(value = "上传时间")
    private LocalDateTime uploadTime;

    /**
     * 上传失败错误信息
     */
    @ExcelProperty(value = "上传错误")
    private String uploadError;

    /**
     * 上传重试次数
     */
    @ExcelProperty(value = "重试次数")
    private Integer retryCount;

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
