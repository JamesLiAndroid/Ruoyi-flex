package com.ruoyi.inspection.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 路线预估明细
 *
 * @author James (Developer Agent)
 * @date 2025-11-21
 */
@Data
public class RouteEstimationDetail implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 路线ID
     */
    private Long routeId;

    /**
     * 路线名称
     */
    private String routeName;

    /**
     * 预估任务数
     */
    private Integer estimatedCount;

    /**
     * 已存在任务数
     */
    private Integer existingCount;

    /**
     * 实际生成数
     */
    private Integer willGenerateCount;

    /**
     * 周期类型
     */
    private String cycleType;

    /**
     * 周期名称
     */
    private String cycleName;

    /**
     * 周期说明
     */
    private String description;
}
