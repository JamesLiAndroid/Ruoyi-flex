package com.ruoyi.inspection.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * 巡查项目可选项内嵌类
 * 用于状态型巡查项目的可选项配置
 *
 * @author James (Developer Agent)
 * @date 2025-11-12
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class InspectionItemOption implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 选项名称（如：正常、异常、待修）
     */
    private String name;

    /**
     * 顺序号（决定显示顺序）
     */
    private Integer order;

}
