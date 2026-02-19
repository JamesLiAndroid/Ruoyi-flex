package com.ruoyi.inspection.domain;

import java.io.Serial;
import java.math.BigDecimal;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import com.mybatisflex.annotation.Column;
import com.ruoyi.common.orm.core.domain.BaseEntity;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 巡检点位实体类
 *
 * @author James (Developer Agent)
 * @date 2025-11-10
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Table(value = "inspection_point")
public class InspectionPoint extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 点位ID（主键）
     */
    @Id(keyType = KeyType.Auto)
    private Long pointId;

    /**
     * 点位编号（同一租户、同一部门内唯一）
     */
    @NotBlank(message = "点位编号不能为空")
    @Size(max = 50, message = "点位编号长度不能超过50个字符")
    private String pointCode;

    /**
     * 点位名称
     */
    @NotBlank(message = "点位名称不能为空")
    @Size(max = 100, message = "点位名称长度不能超过100个字符")
    private String pointName;

    /**
     * 卡ID（同一租户内唯一，用于NFC签到）
     * 格式：8-16位十六进制字符（A-F和0-9）
     */
    @NotBlank(message = "卡ID不能为空")
    @Pattern(regexp = "^[A-F0-9]{8,16}$", message = "卡ID格式错误，必须为8-16位十六进制字符（A-F和0-9）")
    private String cardId;

    /**
     * 卡编号（可选）
     */
    @Size(max = 50, message = "卡编号长度不能超过50个字符")
    private String cardCode;

    /**
     * 经度（WGS84坐标系，范围:-180.0~180.0）
     */
    @DecimalMin(value = "-180.0", message = "经度范围：-180.0 ~ 180.0")
    @DecimalMax(value = "180.0", message = "经度范围：-180.0 ~ 180.0")
    @Digits(integer = 3, fraction = 6, message = "经度小数点后最多6位")
    private BigDecimal longitude;

    /**
     * 纬度（WGS84坐标系，范围:-90.0~90.0）
     */
    @DecimalMin(value = "-90.0", message = "纬度范围：-90.0 ~ 90.0")
    @DecimalMax(value = "90.0", message = "纬度范围：-90.0 ~ 90.0")
    @Digits(integer = 2, fraction = 6, message = "纬度小数点后最多6位")
    private BigDecimal latitude;

    /**
     * 设备类型（数据字典 device_type）
     */
    @Size(max = 50, message = "设备类型长度不能超过50个字符")
    private String deviceType;

    /**
     * 所属部门ID
     */
    @NotNull(message = "所属部门不能为空")
    private Long deptId;

    /**
     * 所属部门名称（非数据库字段，用于查询结果展示）
     */
    @Column(ignore = true)
    private String deptName;

    /**
     * 所在区域
     */
    @Size(max = 100, message = "所在区域长度不能超过100个字符")
    private String region;

    /**
     * 安装位置
     */
    @Size(max = 200, message = "安装位置长度不能超过200个字符")
    private String location;

    /**
     * 备注信息
     */
    @Size(max = 500, message = "备注信息长度不能超过500个字符")
    private String remark;

    /**
     * 是否强制拍照（0=否 1=是）
     */
    private Integer isPhotoRequired;

    /**
     * 配置锁定计数（有未完成任务时 > 0，锁定不可修改）
     */
    @Column("lock_count")
    private Integer lockCount;

    /**
     * 状态（0=正常 1=停用）
     */
    private Integer status;

    /**
     * 删除标志（0=未删除 1=已删除）
     */
    @Column(isLogicDelete = true)
    private Integer delFlag;

}
