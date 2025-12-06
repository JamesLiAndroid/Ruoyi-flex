package com.ruoyi.inspection.domain.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 移动端数据版本响应对象
 *
 * @author James (Developer Agent)
 * @date 2025-11-25
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DataVersionVo {

    /**
     * 路线数据版本（最后更新时间）
     */
    @JsonProperty("routes_version")
    private String routesVersion;

    /**
     * 点位数据版本（最后更新时间）
     */
    @JsonProperty("points_version")
    private String pointsVersion;

    /**
     * 巡查项目数据版本（最后更新时间）
     */
    @JsonProperty("items_version")
    private String itemsVersion;

    /**
     * 任务数据版本（最后更新时间）
     */
    @JsonProperty("tasks_version")
    private String tasksVersion;
}
