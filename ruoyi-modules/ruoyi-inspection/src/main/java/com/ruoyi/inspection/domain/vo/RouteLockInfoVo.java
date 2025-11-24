package com.ruoyi.inspection.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 路线锁定信息VO（用于点位锁定详情）
 *
 * @author James (Developer Agent)
 * @date 2025-11-21
 */
@Data
public class RouteLockInfoVo implements Serializable {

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
     * 路线编号
     */
    private String routeCode;

    /**
     * 任务数量
     */
    private Integer taskCount;

    /**
     * 锁定状态
     */
    private String status;

    /**
     * 锁定计数
     */
    private Integer lockCount;
}
