package com.ruoyi.inspection.domain.config;

import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import java.util.List;

/**
 * 每月周期配置
 *
 * 用于定义每月哪些日期执行巡检任务。
 * 例：days=[1,15,31] 表示每月1日、15日、31日执行
 *
 * @author James (Developer Agent)
 * @date 2025-11-16
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class MonthlyCycleConfig extends CycleConfigJson {

    /**
     * 执行日期数组
     * 值范围1-31，表示每月第几天
     * 至少选择1个日期
     */
    @NotNull(message = "执行日期不能为空")
    @Size(min = 1, max = 31, message = "至少选择1个日期，最多31个")
    @Min(value = 1, message = "日期值必须为1-31")
    @Max(value = 31, message = "日期值必须为1-31")
    private List<Integer> days;

    /**
     * 无效日期处理策略
     * SKIP: 跳过无效日期（如2月31日不生成任务）
     * LAST_DAY: 使用当月最后一天（如2月31日改为2月28/29日）
     */
    @NotNull(message = "无效日期处理策略不能为空")
    @Pattern(regexp = "SKIP|LAST_DAY", message = "策略必须是SKIP或LAST_DAY")
    private String invalidDayStrategy;

    /**
     * 构造方法，设置周期类型为MONTHLY
     */
    public MonthlyCycleConfig() {
        super.setType("MONTHLY");
    }
}
