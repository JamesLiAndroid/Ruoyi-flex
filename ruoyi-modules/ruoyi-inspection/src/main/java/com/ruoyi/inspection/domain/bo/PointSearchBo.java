package com.ruoyi.inspection.domain.bo;

import com.ruoyi.common.orm.core.page.PageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 巡检点搜索请求参数BO（用于路线配置）
 *
 * @author James (Developer Agent)
 * @date 2025-11-20
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "巡检点搜索参数")
public class PointSearchBo extends PageQuery {

    /**
     * 所属部门ID
     */
    @Schema(description = "所属部门ID")
    private Long deptId;

    /**
     * 点位编号（模糊搜索）
     */
    @Schema(description = "点位编号（模糊搜索）")
    private String pointCode;

    /**
     * 点位名称（模糊搜索）
     */
    @Schema(description = "点位名称（模糊搜索）")
    private String pointName;

    /**
     * 卡ID（精确搜索）
     */
    @Schema(description = "卡ID（精确搜索）")
    private String cardId;

    /**
     * 卡编号（模糊搜索）
     */
    @Schema(description = "卡编号（模糊搜索）")
    private String cardCode;

    /**
     * 设备类型（精确匹配）
     */
    @Schema(description = "设备类型（精确匹配）")
    private String deviceType;

    /**
     * 已添加的点位ID列表（用于前端禁用）
     */
    @Schema(description = "已添加的点位ID列表（用于前端禁用显示）")
    private List<Long> excludePointIds;
}
