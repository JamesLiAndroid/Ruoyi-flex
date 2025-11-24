package com.ruoyi.inspection.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 任务预估结果VO
 *
 * @author James (Developer Agent)
 * @date 2025-11-21
 */
@Data
public class TaskEstimationVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 预计生成总数
     */
    private Integer totalEstimated;

    /**
     * 已存在任务数
     */
    private Integer existingCount;

    /**
     * 实际将生成数
     */
    private Integer willGenerate;

    /**
     * 将被覆盖数（仅覆盖模式开启时显示）
     */
    private Integer willOverwrite;

    /**
     * 每条路线的预估明细
     */
    private List<RouteEstimationDetail> details;
}
