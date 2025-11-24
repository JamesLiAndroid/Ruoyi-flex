package com.ruoyi.inspection.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 路线锁定状态VO
 *
 * @author James (Developer Agent)
 * @date 2025-11-21
 */
@Data
public class RouteLockStatusVo implements Serializable {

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
     * 锁定计数
     */
    private Integer lockCount;

    /**
     * 是否已锁定
     */
    private Boolean isLocked;

    /**
     * 版本号
     */
    private Integer version;

    /**
     * 最后更新时间
     */
    private Date lastUpdateTime;

    /**
     * 相关任务列表
     */
    private List<TaskLockInfoVo> relatedTasks;
}
