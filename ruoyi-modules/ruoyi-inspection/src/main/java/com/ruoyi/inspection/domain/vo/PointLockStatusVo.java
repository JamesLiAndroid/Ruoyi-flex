package com.ruoyi.inspection.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 点位锁定状态VO
 *
 * @author James (Developer Agent)
 * @date 2025-11-21
 */
@Data
public class PointLockStatusVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 点位ID
     */
    private Long pointId;

    /**
     * 点位名称
     */
    private String pointName;

    /**
     * 点位编号
     */
    private String pointCode;

    /**
     * 锁定计数（被多少条路线引用）
     */
    private Integer lockCount;

    /**
     * 是否已锁定
     */
    private Boolean isLocked;

    /**
     * 关联的锁定路线列表
     */
    private List<RouteLockInfoVo> relatedRoutes;
}
