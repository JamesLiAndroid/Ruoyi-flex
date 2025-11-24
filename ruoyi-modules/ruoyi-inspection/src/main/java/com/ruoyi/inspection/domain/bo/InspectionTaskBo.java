package com.ruoyi.inspection.domain.bo;

import com.ruoyi.common.orm.core.page.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.util.List;

/**
 * 巡检任务查询业务对象
 *
 * @author James (Developer Agent)
 * @date 2025-11-22
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class InspectionTaskBo extends PageQuery {

    /**
     * 开始日期（任务日期范围筛选）
     */
    private LocalDate startDate;

    /**
     * 结束日期（任务日期范围筛选）
     */
    private LocalDate endDate;

    /**
     * 所属部门ID
     */
    private Long deptId;

    /**
     * 巡检路线ID
     */
    private Long routeId;

    /**
     * 任务状态列表（支持多选）
     */
    private List<String> statuses;

    /**
     * 周期类型
     */
    private String cycleType;

    /**
     * 路线名称（模糊查询）
     */
    private String routeName;
}
