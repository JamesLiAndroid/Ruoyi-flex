package com.ruoyi.inspection.service;

import com.ruoyi.inspection.domain.vo.DataVersionVo;
import com.ruoyi.inspection.domain.vo.InspectionTaskVo;
import com.ruoyi.inspection.domain.bo.InspectionTaskBo;

import java.util.List;
import java.util.Map;

/**
 * 移动端数据服务接口
 *
 * @author James (Developer Agent)
 * @date 2025-11-25
 */
public interface IMobileDataService {

    /**
     * 获取数据版本信息
     * 返回各表的最后更新时间，用于移动端判断是否需要同步
     *
     * @return 数据版本信息
     */
    DataVersionVo getDataVersion();

    /**
     * 获取巡检任务列表（移动端增强版）
     * 支持按日期和状态筛选
     *
     * @param bo 任务查询参数（包含日期、状态等）
     * @return 任务列表（包含路线信息、点位进度等）
     */
    List<InspectionTaskVo> getTaskList(InspectionTaskBo bo);

    /**
     * 获取巡检任务详情（移动端）
     * 包含路线信息和点位列表
     *
     * @param taskId 任务ID
     * @return 任务详情
     */
    InspectionTaskVo getTaskDetail(Long taskId);

    // 注意：以下任务操作方法已不再使用，相关功能已迁移至 MobileTaskController
    // - startInspection - 开始巡检
    // - getCurrentPointIndex - 获取当前点位序号
    // - getTaskStatistics - 任务统计
    // - uploadInspectionRecords - 上传巡检记录
}

