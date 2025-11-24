package com.ruoyi.inspection.domain.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 任务巡检点视图对象
 *
 * @author James (Developer Agent)
 * @date 2025-11-22
 */
@Data
public class TaskPointVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 点位ID
     */
    private Long pointId;

    /**
     * 点位编号
     */
    private String pointCode;

    /**
     * 点位名称
     */
    private String pointName;

    /**
     * 卡ID
     */
    private String cardId;

    /**
     * 卡编号
     */
    private String cardCode;

    /**
     * 设备类型
     */
    private String deviceType;

    /**
     * 设备类型标签
     */
    private String deviceTypeLabel;

    /**
     * 是否强制拍照
     */
    private Boolean isPhotoRequired;

    /**
     * 在路线中的顺序号
     */
    private Integer sequenceNum;

    /**
     * 所在区域
     */
    private String region;

    /**
     * 安装位置
     */
    private String location;

    /**
     * 巡查项目列表
     */
    private List<TaskItemVo> items;
}
