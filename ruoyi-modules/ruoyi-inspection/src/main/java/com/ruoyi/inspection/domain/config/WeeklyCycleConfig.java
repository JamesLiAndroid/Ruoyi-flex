package com.ruoyi.inspection.domain.config;

import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.List;

/**
 * 每周周期配置
 *
 * 用于定义每周哪些天执行巡检任务。
 * 例：weekdays=[1,3,5] 表示每周一、三、五执行
 *
 * @author James (Developer Agent)
 * @date 2025-11-16
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WeeklyCycleConfig extends CycleConfigJson {

    /**
     * 执行星期数组
     * 值范围1-7，1=周一，2=周二，...，7=周日
     * 至少选择1个星期
     */
    @NotNull(message = "执行星期不能为空")
    @Size(min = 1, max = 7, message = "至少选择1个星期，最多7个")
    @Min(value = 1, message = "星期值必须为1-7")
    @Max(value = 7, message = "星期值必须为1-7")
    private List<Integer> weekdays;

    /**
     * 构造方法，设置周期类型为WEEKLY
     */
    public WeeklyCycleConfig() {
        super.setType("WEEKLY");
    }
}
