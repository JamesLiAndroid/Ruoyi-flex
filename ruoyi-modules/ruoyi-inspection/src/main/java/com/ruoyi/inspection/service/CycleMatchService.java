package com.ruoyi.inspection.service;

import com.ruoyi.inspection.domain.InspectionCycle;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 周期匹配服务
 *
 * @author James (Developer Agent)
 * @date 2025-11-21
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class CycleMatchService {

    /**
     * 判断指定日期是否匹配周期规则
     *
     * @param cycle 周期配置
     * @param date 目标日期
     * @return 是否匹配
     */
    public boolean matchCycleRule(InspectionCycle cycle, LocalDate date) {
        // 检查是否在有效期内
        if (cycle.getEffectiveDate() != null && date.isBefore(cycle.getEffectiveDate())) {
            return false;
        }
        if (cycle.getExpiryDate() != null && date.isAfter(cycle.getExpiryDate())) {
            return false;
        }

        // 解析周期配置
        String configJson = cycle.getConfigJson();
        if (configJson == null || configJson.trim().isEmpty()) {
            log.warn("周期配置为空: cycleId={}", cycle.getCycleId());
            return false;
        }

        String cycleType = cycle.getCycleType();
        try {
            switch (cycleType) {
                case "DAILY":
                    return matchDailyCycle(date);
                case "WEEKLY":
                    return matchWeeklyCycle(configJson, date);
                case "MONTHLY":
                    return matchMonthlyCycle(configJson, date);
                case "YEARLY":
                    return matchYearlyCycle(configJson, date);
                case "AD_HOC":
                    return matchAdHocCycle(configJson, date);
                default:
                    log.warn("未知周期类型: cycleType={}", cycleType);
                    return false;
            }
        } catch (Exception e) {
            log.error("周期匹配异常: cycleId={}, date={}, configJson={}", cycle.getCycleId(), date, configJson, e);
            return false;
        }
    }

    /**
     * 匹配每日周期
     * DAILY: 每天都匹配
     */
    private boolean matchDailyCycle(LocalDate date) {
        return true;
    }

    /**
     * 匹配每周周期
     * WEEKLY: config = {"type":"WEEKLY","weekdays":[1,3,5]}
     */
    private boolean matchWeeklyCycle(String configJson, LocalDate date) {
        // 解析配置
        com.alibaba.fastjson2.JSONObject config = com.alibaba.fastjson2.JSONObject.parseObject(configJson);
        if (!config.containsKey("weekdays")) {
            log.warn("WEEKLY周期配置缺少weekdays字段");
            return false;
        }

        // 转换为Integer列表
        List<Integer> weekdays;
        try {
            weekdays = config.getJSONArray("weekdays").toList(Integer.class);
        } catch (Exception e) {
            log.error("解析weekdays失败", e);
            return false;
        }

        // Java中的星期几: 1=周一, 2=周二, ..., 7=周日
        int dayOfWeek = date.getDayOfWeek().getValue();
        return weekdays.contains(dayOfWeek);
    }

    /**
     * 匹配每月周期
     * MONTHLY: config = {"type":"MONTHLY","days":[1,15,31],"invalidDayStrategy":"LAST_DAY"}
     */
    private boolean matchMonthlyCycle(String configJson, LocalDate date) {
        // 解析配置
        com.alibaba.fastjson2.JSONObject config = com.alibaba.fastjson2.JSONObject.parseObject(configJson);
        if (!config.containsKey("days")) {
            log.warn("MONTHLY周期配置缺少days字段");
            return false;
        }

        // 转换为Integer列表
        List<Integer> days;
        try {
            days = config.getJSONArray("days").toList(Integer.class);
        } catch (Exception e) {
            log.error("解析days失败", e);
            return false;
        }

        int dayOfMonth = date.getDayOfMonth();

        // 直接匹配
        if (days.contains(dayOfMonth)) {
            return true;
        }

        // 处理无效日期（如31号但该月只有30天）
        String strategy = config.containsKey("invalidDayStrategy") ? config.getString("invalidDayStrategy") : "SKIP";
        if ("LAST_DAY".equals(strategy) && days.contains(31)) {
            int lastDay = date.lengthOfMonth();
            return dayOfMonth == lastDay;
        }

        return false;
    }

    /**
     * 匹配每年周期
     * YEARLY: config = {"type":"YEARLY","dates":["01-01","06-01","10-01"]}
     */
    private boolean matchYearlyCycle(String configJson, LocalDate date) {
        // 解析配置
        com.alibaba.fastjson2.JSONObject config = com.alibaba.fastjson2.JSONObject.parseObject(configJson);
        if (!config.containsKey("dates")) {
            log.warn("YEARLY周期配置缺少dates字段");
            return false;
        }

        // 转换为String列表
        List<String> dates;
        try {
            dates = config.getJSONArray("dates").toList(String.class);
        } catch (Exception e) {
            log.error("解析dates失败", e);
            return false;
        }

        // 格式化日期为MM-DD
        String monthDay = String.format("%02d-%02d", date.getMonthValue(), date.getDayOfMonth());
        return dates.contains(monthDay);
    }

    /**
     * 匹配临时周期
     * AD_HOC: config = {"type":"AD_HOC","dates":["2025-11-05","2025-11-15"]}
     */
    private boolean matchAdHocCycle(String configJson, LocalDate date) {
        // 解析配置
        com.alibaba.fastjson2.JSONObject config = com.alibaba.fastjson2.JSONObject.parseObject(configJson);
        if (!config.containsKey("dates")) {
            log.warn("AD_HOC周期配置缺少dates字段");
            return false;
        }

        // 转换为String列表
        List<String> dates;
        try {
            dates = config.getJSONArray("dates").toList(String.class);
        } catch (Exception e) {
            log.error("解析dates失败", e);
            return false;
        }

        // 格式化日期为YYYY-MM-DD
        String dateStr = date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        return dates.contains(dateStr);
    }
}
