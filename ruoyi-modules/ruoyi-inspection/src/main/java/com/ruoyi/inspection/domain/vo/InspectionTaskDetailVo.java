package com.ruoyi.inspection.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 巡检任务详情视图对象
 *
 * @author James (Developer Agent)
 * @date 2025-11-22
 */
@Data
public class InspectionTaskDetailVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 任务ID
     */
    private Long taskId;

    /**
     * 所属部门ID
     */
    private Long deptId;

    /**
     * 所属部门名称
     */
    private String deptName;

    /**
     * 关联路线ID
     */
    private Long routeId;

    /**
     * 路线名称
     */
    private String routeName;

    /**
     * 路线编号
     */
    private String routeCode;

    /**
     * 关联周期ID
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
     * 关联时段ID
     */
    private Long periodId;

    /**
     * 时段名称
     */
    private String periodName;

    /**
     * 任务日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate taskDate;

    /**
     * 周期配置快照（JSON格式）
     */
    private String cycleSnapshot;

    /**
     * 周期快照解析后的对象
     */
    private Map<String, Object> cycleSnapshotData;

    /**
     * 时段配置快照（JSON格式）
     */
    private String periodSnapshot;

    /**
     * 时段快照解析后的对象
     */
    private Map<String, Object> periodSnapshotData;

    /**
     * 任务状态
     */
    private String status;

    /**
     * 乐观锁版本号
     */
    private Integer version;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 创建人
     */
    private Long createBy;

    /**
     * 创建人姓名
     */
    private String createByName;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /**
     * 更新人姓名
     */
    private String updateByName;

    /**
     * 巡检点列表
     */
    private List<TaskPointVo> points;
}
