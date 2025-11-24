package com.ruoyi.inspection.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 锁定计数异常VO
 *
 * @author James (Developer Agent)
 * @date 2025-11-21
 */
@Data
public class LockCountExceptionVo implements Serializable {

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
     * 当前lock_count值
     */
    private Integer lockCount;

    /**
     * 实际任务数量
     */
    private Integer actualCount;

    /**
     * 差异数量
     */
    private Integer difference;

    /**
     * 异常类型（OVER_COUNTED, UNDER_COUNTED）
     */
    private String exceptionType;
}
