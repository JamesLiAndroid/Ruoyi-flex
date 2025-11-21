package com.ruoyi.inspection.domain;

import java.io.Serial;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import com.ruoyi.common.orm.core.domain.BaseEntity;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 路线点位关联实体类
 *
 * @author James (Developer Agent)
 * @date 2025-11-18
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Table(value = "inspection_route_point")
public class InspectionRoutePoint extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 路线点位关联ID（主键）
     */
    @Id(keyType = KeyType.Auto)
    private Long routePointId;

    /**
     * 路线ID
     */
    @NotNull(message = "路线ID不能为空")
    private Long routeId;

    /**
     * 点位ID
     */
    @NotNull(message = "点位ID不能为空")
    private Long pointId;

    /**
     * 巡检顺序（从1开始递增）
     */
    @NotNull(message = "巡检顺序不能为空")
    private Integer orderNum;

    /**
     * 是否强制拍照（0=否 1=是）
     */
    private Boolean isPhotoRequired;

    /**
     * 删除标志（0=未删除 1=已删除）
     */
    private Integer deleted;
}
