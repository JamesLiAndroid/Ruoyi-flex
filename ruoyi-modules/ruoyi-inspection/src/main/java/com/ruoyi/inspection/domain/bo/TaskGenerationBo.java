package com.ruoyi.inspection.domain.bo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 任务生成请求参数BO
 *
 * @author James (Developer Agent)
 * @date 2025-11-21
 */
@Data
public class TaskGenerationBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 开始日期
     */
    @NotNull(message = "开始日期不能为空")
    private LocalDate startDate;

    /**
     * 结束日期
     */
    @NotNull(message = "结束日期不能为空")
    private LocalDate endDate;

    /**
     * 所属部门ID
     */
    @NotNull(message = "所属部门不能为空")
    private Long deptId;

    /**
     * 路线ID列表
     */
    @NotEmpty(message = "请至少选择一条巡检路线")
    @Size(max = 100, message = "一次最多选择100条路线")
    private List<Long> routeIds;

    /**
     * 是否覆盖已有任务
     */
    private Boolean overwrite = false;
}
