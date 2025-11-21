package com.ruoyi.inspection.domain.bo;

import com.ruoyi.inspection.domain.InspectionRoutePoint;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

/**
 * 路线点位BO（用于新增/编辑路线时批量添加点位）
 *
 * @author James (Developer Agent)
 * @date 2025-11-18
 */
@Data
@AutoMapper(target = InspectionRoutePoint.class)
public class RoutePointBo {

    /**
     * 点位ID
     */
    private Long pointId;

    /**
     * 巡检顺序
     */
    private Integer orderNum;

    /**
     * 是否强制拍照（0=否 1=是）
     */
    private Boolean isPhotoRequired;
}
