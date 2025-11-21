package com.ruoyi.inspection.domain.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.github.linpeilie.annotations.AutoMapper;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 巡检点搜索结果VO（用于路线配置）
 *
 * @author James (Developer Agent)
 * @date 2025-11-20
 */
@Data
@AutoMapper(target = com.ruoyi.inspection.domain.InspectionPoint.class)
@Schema(description = "巡检点搜索结果视图对象")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PointSearchVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 点位ID
     */
    @Schema(description = "点位ID")
    private Long pointId;

    /**
     * 点位编号
     */
    @Schema(description = "点位编号")
    private String pointCode;

    /**
     * 点位名称
     */
    @Schema(description = "点位名称")
    private String pointName;

    /**
     * 卡编号
     */
    @Schema(description = "卡编号")
    private String cardCode;

    /**
     * 卡ID（完整）
     */
    @Schema(description = "卡ID（完整）")
    private String cardId;

    /**
     * 卡ID（前8位）
     */
    @Schema(description = "卡ID（前8位）")
    private String cardIdShort;

    /**
     * 设备类型
     */
    @Schema(description = "设备类型")
    private String deviceType;

    /**
     * 设备类型标签（数据字典翻译后）
     */
    @Schema(description = "设备类型标签")
    private String deviceTypeLabel;

    /**
     * 所属部门ID
     */
    @Schema(description = "所属部门ID")
    private Long deptId;

    /**
     * 所属部门名称
     */
    @Schema(description = "所属部门名称")
    private String deptName;

    /**
     * 是否已添加到路线
     */
    @Schema(description = "是否已添加到路线")
    private Boolean isAdded;
}
