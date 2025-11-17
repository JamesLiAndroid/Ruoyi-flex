package com.ruoyi.inspection.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

/**
 * 二维码批量任务响应视图对象
 *
 * @author James (Developer Agent)
 * @date 2025-11-17
 */
@Data
@AutoMapper(target = com.ruoyi.inspection.domain.bo.QrcodeBatchGenerateBo.class)
public class QrcodeBatchTaskVo {

    /**
     * 任务ID
     */
    private String taskId;

    /**
     * 任务状态：processing/completed/failed
     */
    private String status;

    /**
     * 总数量
     */
    private Integer total;

    /**
     * 已完成数量
     */
    private Integer completed;

    /**
     * 下载链接
     */
    private String downloadUrl;
}
