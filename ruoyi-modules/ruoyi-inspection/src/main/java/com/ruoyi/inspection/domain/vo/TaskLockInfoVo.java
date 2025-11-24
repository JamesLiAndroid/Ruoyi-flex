package com.ruoyi.inspection.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * 任务锁定信息VO
 *
 * @author James (Developer Agent)
 * @date 2025-11-21
 */
@Data
public class TaskLockInfoVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 任务ID
     */
    private Long taskId;

    /**
     * 任务日期
     */
    private LocalDate taskDate;

    /**
     * 任务状态
     */
    private String status;

    /**
     * 任务状态标签
     */
    private String statusLabel;

    /**
     * 巡检员ID
     */
    private Long inspectorId;

    /**
     * 巡检员姓名
     */
    private String inspectorName;
}
