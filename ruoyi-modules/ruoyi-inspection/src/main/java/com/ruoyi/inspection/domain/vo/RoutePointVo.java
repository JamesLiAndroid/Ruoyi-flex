package com.ruoyi.inspection.domain.vo;

import java.io.Serializable;

import lombok.Data;

/**
 * 路线点位VO（用于展示路线绑定的点位列表）
 *
 * @author James (Developer Agent)
 * @date 2025-11-18
 */
@Data
public class RoutePointVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 路线点位关联ID
     */
    private Long routePointId;

    /**
     * 点位ID
     */
    private Long pointId;

    /**
     * 点位编号
     */
    private String pointCode;

    /**
     * 点位名称
     */
    private String pointName;

    /**
     * 安装位置
     */
    private String location;

    /**
     * 巡检顺序
     */
    private Integer orderNum;

    /**
     * 是否强制拍照（0=否 1=是）
     */
    private Boolean isPhotoRequired;
}
