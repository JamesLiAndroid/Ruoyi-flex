package com.ruoyi.inspection.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 生成日志
 *
 * @author James (Developer Agent)
 * @date 2025-11-21
 */
@Data
public class GenerationLog implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 时间
     */
    private String time;

    /**
     * 级别
     */
    private String level;

    /**
     * 路线名称
     */
    private String routeName;

    /**
     * 任务日期
     */
    private String taskDate;

    /**
     * 消息
     */
    private String message;
}
