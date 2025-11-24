package com.ruoyi.inspection.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 任务生成进度VO
 *
 * @author James (Developer Agent)
 * @date 2025-11-21
 */
@Data
public class TaskGenerationProgressVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 任务ID
     */
    private String taskId;

    /**
     * 状态
     */
    private String status;

    /**
     * 百分比
     */
    private Integer percentage;

    /**
     * 当前处理步骤
     */
    private String currentStep;

    /**
     * 已处理数
     */
    private Integer processedCount;

    /**
     * 总数
     */
    private Integer totalCount;

    /**
     * 成功数
     */
    private Integer successCount;

    /**
     * 跳过数
     */
    private Integer skipCount;

    /**
     * 失败数
     */
    private Integer failCount;

    /**
     * 覆盖数（仅覆盖模式显示）
     */
    private Integer overwriteCount;

    /**
     * 已耗时（毫秒）
     */
    private Long elapsedTimeMs;

    /**
     * 预计剩余（毫秒）
     */
    private Long estimatedRemainingMs;

    /**
     * 详细日志
     */
    private List<GenerationLog> logs;

    /**
     * 错误信息
     */
    private String errorMessage;
}
