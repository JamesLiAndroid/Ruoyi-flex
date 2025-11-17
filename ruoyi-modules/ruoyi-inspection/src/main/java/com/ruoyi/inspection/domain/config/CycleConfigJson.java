package com.ruoyi.inspection.domain.config;

import lombok.Data;

/**
 * 周期配置JSON基类
 *
 * 所有周期类型配置的父类，包含通用字段。
 * 存储在inspection_cycle.config_json字段中，使用JSON格式。
 *
 * @author James (Developer Agent)
 * @date 2025-11-16
 */
@Data
public class CycleConfigJson {

    /**
     * 周期类型
     * 必须与InspectionCycle.cycle_type字段保持一致
     * 取值：DAILY、WEEKLY、MONTHLY、YEARLY、AD_HOC
     */
    private String type;
}
