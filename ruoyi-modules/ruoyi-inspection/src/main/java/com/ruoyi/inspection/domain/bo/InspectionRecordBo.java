package com.ruoyi.inspection.domain.bo;

import com.ruoyi.common.orm.core.domain.BaseEntity;
import com.ruoyi.inspection.domain.InspectionRecord;
import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 巡检记录业务对象
 *
 * @author James (Developer Agent)
 * @date 2025-11-26
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = InspectionRecord.class, reverseConvertGenerate = false)
public class InspectionRecordBo extends BaseEntity {

    /**
     * 记录ID（主键，更新时必填）
     */
    private Long recordId;

    /**
     * 任务ID
     */
    @NotNull(message = "任务ID不能为空")
    private Long taskId;

    /**
     * 点位ID
     */
    @NotNull(message = "点位ID不能为空")
    private Long pointId;

    /**
     * 巡检员ID
     */
    @NotNull(message = "巡检员ID不能为空")
    private Long inspectorId;

    /**
     * 验证方式（NFC/QRCODE）
     */
    @Size(max = 20, message = "验证方式长度不能超过20个字符")
    private String verificationMethod;

    /**
     * NFC卡UID
     */
    @Size(max = 50, message = "NFC卡UID长度不能超过50个字符")
    private String nfcUid;

    /**
     * 二维码内容
     */
    private String qrcodeContent;

    /**
     * 巡检时间
     */
    @NotNull(message = "巡检时间不能为空")
    private LocalDateTime inspectionTime;

    /**
     * 照片数量
     */
    private Integer photoCount;

    /**
     * 照片路径列表（逗号分隔）
     */
    private String photoPaths;

    /**
     * 备注信息
     */
    @Size(max = 500, message = "备注信息长度不能超过500个字符")
    private String remark;

    /**
     * GPS经度
     */
    @DecimalMin(value = "-180.0", message = "经度范围：-180.0 ~ 180.0")
    @DecimalMax(value = "180.0", message = "经度范围：-180.0 ~ 180.0")
    @Digits(integer = 3, fraction = 6, message = "经度小数点后最多6位")
    private BigDecimal longitude;

    /**
     * GPS纬度
     */
    @DecimalMin(value = "-90.0", message = "纬度范围：-90.0 ~ 90.0")
    @DecimalMax(value = "90.0", message = "纬度范围：-90.0 ~ 90.0")
    @Digits(integer = 2, fraction = 6, message = "纬度小数点后最多6位")
    private BigDecimal latitude;

    /**
     * 巡检状态（PENDING=待巡检，COMPLETED=已完成，SKIPPED=已跳检）
     */
    @Size(max = 20, message = "巡检状态长度不能超过20个字符")
    private String status;

    /**
     * 跳检原因
     */
    @Size(max = 500, message = "跳检原因长度不能超过500个字符")
    private String skipReason;

    /**
     * 跳检备注说明
     */
    private String skipRemark;

    /**
     * 跳检操作时间
     */
    private LocalDateTime skipTime;

    /**
     * 上传状态（PENDING=待上传，UPLOADED=已上传，FAILED=上传失败）
     */
    @Size(max = 20, message = "上传状态长度不能超过20个字符")
    private String uploadStatus;

    /**
     * 上传成功时间
     */
    private LocalDateTime uploadTime;

    /**
     * 上传失败错误信息
     */
    private String uploadError;

    /**
     * 上传重试次数
     */
    private Integer retryCount;

    /**
     * 同步状态（PENDING/SYNCED/FAILED）
     */
    private String syncStatus;

}
