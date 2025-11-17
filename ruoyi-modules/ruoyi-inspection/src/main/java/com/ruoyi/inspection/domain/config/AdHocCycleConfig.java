package com.ruoyi.inspection.domain.config;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.jackson.Jacksonized;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
import java.util.List;

/**
 * 临时周期配置
 *
 * 用于定义一次性任务的执行日期。
 * 例：dates=["2025-11-05","2025-11-15"] 表示在2025年11月5日和15日执行
 *
 * @author James (Developer Agent)
 * @date 2025-11-16
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Jacksonized
public class AdHocCycleConfig extends CycleConfigJson {

    /**
     * 执行日期数组
     * 格式：YYYY-MM-DD，如"2025-11-05"
     * 至少选择1个日期
     */
    @NotNull(message = "执行日期不能为空")
    @Size(min = 1, message = "至少选择1个日期")
    @Pattern(regexp = "^\\d{4}-(0[1-9]|1[0-2])-(0[1-9]|[12][0-9]|3[01])$", message = "日期格式必须为YYYY-MM-DD")
    private List<String> dates;

    /**
     * 构造方法，设置周期类型为AD_HOC
     */
    public AdHocCycleConfig() {
        super.setType("AD_HOC");
    }
}
