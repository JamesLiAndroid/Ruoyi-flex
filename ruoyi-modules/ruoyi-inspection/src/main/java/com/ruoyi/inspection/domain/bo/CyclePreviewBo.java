package com.ruoyi.inspection.domain.bo;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;
import java.io.Serializable;

/**
 * 巡检周期预览请求参数对象
 *
 * 用于接收预览请求的参数
 *
 * @author James (Developer Agent)
 * @date 2025-11-17
 */
@Data
public class CyclePreviewBo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 预览数量
     * 默认10次，可选10/20/30/50
     */
    @Min(value = 1, message = "预览数量最小为1")
    @Max(value = 100, message = "预览数量最大为100")
    private Integer previewCount = 10;

    /**
     * 开始日期（可选）
     * 格式：yyyy-MM-dd
     * 如果不指定，则从当前日期或生效日期开始计算
     */
    private String startDate;
}
