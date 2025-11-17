package com.ruoyi.inspection.domain.config;

import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
import java.util.List;

/**
 * 每年周期配置
 *
 * 用于定义每年哪些月份和日期执行巡检任务。
 * 例：dates=["01-01","06-01","10-01"] 表示每年1月1日、6月1日、10月1日执行
 *
 * @author James (Developer Agent)
 * @date 2025-11-16
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class YearlyCycleConfig extends CycleConfigJson {

    /**
     * 执行月份和日期数组
     * 格式：MM-DD，如"01-01"表示1月1日，"12-31"表示12月31日
     * 至少选择1个日期
     */
    @NotNull(message = "执行日期不能为空")
    @Size(min = 1, message = "至少选择1个日期")
    @Pattern(regexp = "^(0[1-9]|1[0-2])-(0[1-9]|[12][0-9]|3[01])$", message = "日期格式必须为MM-DD")
    private List<String> dates;

    /**
     * 无效日期处理策略
     * SKIP: 跳过无效日期（如非闰年的2月29日不生成任务）
     * LAST_DAY: 使用当月最后一天（如非闰年2月29日改为2月28日）
     */
    @NotNull(message = "无效日期处理策略不能为空")
    @Pattern(regexp = "SKIP|LAST_DAY", message = "策略必须是SKIP或LAST_DAY")
    private String invalidDayStrategy;

    /**
     * 构造方法，设置周期类型为YEARLY
     */
    public YearlyCycleConfig() {
        super.setType("YEARLY");
    }
}
