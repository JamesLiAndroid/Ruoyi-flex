package com.ruoyi.inspection.domain.config;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 每日周期配置
 *
 * 每日周期不需要额外配置，系统每天会根据关联时段自动生成任务。
 *
 * @author James (Developer Agent)
 * @date 2025-11-16
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class DailyCycleConfig extends CycleConfigJson {

    /**
     * 构造方法，设置周期类型为DAILY
     */
    public DailyCycleConfig() {
        super.setType("DAILY");
    }
}
