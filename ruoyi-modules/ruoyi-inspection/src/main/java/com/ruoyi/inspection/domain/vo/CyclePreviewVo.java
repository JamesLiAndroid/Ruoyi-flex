package com.ruoyi.inspection.domain.vo;

import lombok.Data;
import java.io.Serializable;
import java.util.List;

/**
 * 巡检周期预览响应对象
 *
 * 用于返回周期预览信息，包括周期配置摘要和预览执行日期列表
 *
 * @author James (Developer Agent)
 * @date 2025-11-17
 */
@Data
public class CyclePreviewVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 周期配置信息
     */
    private CycleInfo cycleInfo;

    /**
     * 预览执行日期列表
     */
    private List<PreviewItemVo> previewList;

    /**
     * 周期配置信息内部类
     */
    @Data
    public static class CycleInfo implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * 周期ID
         */
        private Long cycleId;

        /**
         * 周期名称
         */
        private String cycleName;

        /**
         * 周期类型
         */
        private String cycleType;

        /**
         * 周期类型标签（中文）
         */
        private String cycleTypeLabel;

        /**
         * 关联时段名称
         */
        private String periodName;

        /**
         * 生效日期 (yyyy-MM-dd)
         */
        private String effectiveDate;

        /**
         * 失效日期 (yyyy-MM-dd)
         */
        private String expiryDate;

        /**
         * 周期配置详情显示文本
         * 例如：
         * - 每日：每天执行
         * - 每周：执行星期：周一、周三、周五
         * - 每月：执行日期：1日、15日、31日；策略：当月最后一天
         */
        private String configDisplay;
    }
}
