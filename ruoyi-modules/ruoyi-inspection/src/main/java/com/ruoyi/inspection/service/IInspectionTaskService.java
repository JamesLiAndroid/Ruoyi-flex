package com.ruoyi.inspection.service;

import com.ruoyi.common.orm.core.page.TableDataInfo;
import com.ruoyi.common.orm.core.service.IBaseService;
import com.ruoyi.inspection.domain.InspectionTask;
import com.ruoyi.inspection.domain.bo.InspectionTaskBo;
import com.ruoyi.inspection.domain.bo.TaskGenerationBo;
import com.ruoyi.inspection.domain.vo.InspectionTaskDetailVo;
import com.ruoyi.inspection.domain.vo.InspectionTaskVo;
import com.ruoyi.inspection.domain.vo.TaskEstimationVo;
import com.ruoyi.inspection.domain.vo.TaskGenerationProgressVo;
import com.ruoyi.inspection.domain.vo.TaskPointVo;

import java.util.List;

/**
 * 巡检任务Service接口
 *
 * @author James (Developer Agent)
 * @date 2025-11-21
 */
public interface IInspectionTaskService extends IBaseService<InspectionTask> {

    // ==================== Story 3.6 新增方法 ====================

    /**
     * 分页查询巡检任务列表
     *
     * @param bo 查询参数
     * @return 分页结果
     */
    TableDataInfo<InspectionTaskVo> selectTaskPage(InspectionTaskBo bo);

    /**
     * 查询任务详情
     *
     * @param taskId 任务ID
     * @return 任务详情
     */
    InspectionTaskDetailVo selectTaskDetailById(Long taskId);

    /**
     * 查询任务的巡检点列表
     *
     * @param taskId 任务ID
     * @return 巡检点列表
     */
    List<TaskPointVo> selectTaskPoints(Long taskId);

    /**
     * 批量删除任务
     *
     * @param taskIds 任务ID数组
     * @return 删除结果
     */
    int deleteTaskByIds(Long[] taskIds);

    // ==================== Story 3.4 已有方法 ====================

    /**
     * 预估生成任务数量
     *
     * @param bo 生成参数
     * @return 预估结果
     */
    TaskEstimationVo estimateGeneration(TaskGenerationBo bo);

    /**
     * 异步生成任务
     *
     * @param bo 生成参数
     * @return 任务ID
     */
    String generateTasksAsync(TaskGenerationBo bo);

    /**
     * 查询生成进度
     *
     * @param taskId 任务ID
     * @return 进度信息
     */
    TaskGenerationProgressVo getGenerationProgress(String taskId);

    /**
     * 取消任务生成
     *
     * @param taskId 任务ID
     */
    void cancelGeneration(String taskId);
}
