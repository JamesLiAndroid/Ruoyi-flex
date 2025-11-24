package com.ruoyi.inspection.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.ruoyi.common.core.core.domain.AjaxResult;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.orm.core.page.TableDataInfo;
import com.ruoyi.common.web.core.BaseController;
import com.ruoyi.inspection.domain.bo.InspectionTaskBo;
import com.ruoyi.inspection.domain.bo.TaskGenerationBo;
import com.ruoyi.inspection.domain.vo.*;
import com.ruoyi.inspection.service.IInspectionTaskService;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 巡检任务管理Controller
 *
 * @author James (Developer Agent)
 * @date 2025-11-21
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/inspection/task")
public class InspectionTaskController extends BaseController {

    @Resource
    private IInspectionTaskService taskService;

    /**
     * 查询巡检任务列表（Story 3.6）
     */
    @SaCheckPermission("inspection:task:list")
    @GetMapping("/list")
    public TableDataInfo<InspectionTaskVo> list(InspectionTaskBo bo) {
        return taskService.selectTaskPage(bo);
    }

    /**
     * 获取巡检任务详情（Story 3.6）
     */
    @SaCheckPermission("inspection:task:query")
    @GetMapping("/{taskId}")
    public AjaxResult getInfo(@PathVariable Long taskId) {
        InspectionTaskDetailVo vo = taskService.selectTaskDetailById(taskId);
        return AjaxResult.success(vo);
    }

    /**
     * 获取任务的巡检点列表（Story 3.6 - 展开行使用）
     */
    @SaCheckPermission("inspection:task:query")
    @GetMapping("/{taskId}/points")
    public AjaxResult getTaskPoints(@PathVariable Long taskId) {
        return AjaxResult.success(taskService.selectTaskPoints(taskId));
    }

    /**
     * 删除巡检任务（Story 3.6）
     */
    @SaCheckPermission("inspection:task:remove")
    @Log(title = "巡检任务", businessType = BusinessType.DELETE)
    @DeleteMapping("/{taskIds}")
    public AjaxResult remove(@PathVariable Long[] taskIds) {
        return toAjax(taskService.deleteTaskByIds(taskIds));
    }

    /**
     * 预估生成任务数量（Story 3.4）
     */
    @SaCheckPermission("inspection:task:generate")
    @PostMapping("/estimate")
    public AjaxResult estimateGeneration(@RequestBody TaskGenerationBo bo) {
        TaskEstimationVo vo = taskService.estimateGeneration(bo);
        return AjaxResult.success(vo);
    }

    /**
     * 异步生成任务
     */
    @SaCheckPermission("inspection:task:generate")
    @Log(title = "手动生成巡检任务", businessType = BusinessType.OTHER)
    @PostMapping("/generate-async")
    public AjaxResult generateTasksAsync(@RequestBody TaskGenerationBo bo) {
        String taskId = taskService.generateTasksAsync(bo);
        // 返回包含taskId的对象，匹配前端期望的res.data.taskId格式
        java.util.Map<String, String> result = new java.util.HashMap<>();
        result.put("taskId", taskId);
        result.put("message", "任务已提交，正在后台处理");
        return AjaxResult.success(result);
    }

    /**
     * 查询生成进度
     */
    @SaCheckPermission("inspection:task:query")
    @GetMapping("/generation-progress/{taskId}")
    public AjaxResult getGenerationProgress(@PathVariable String taskId) {
        TaskGenerationProgressVo vo = taskService.getGenerationProgress(taskId);
        return AjaxResult.success(vo);
    }

    /**
     * 取消任务生成
     */
    @SaCheckPermission("inspection:task:generate")
    @Log(title = "取消任务生成", businessType = BusinessType.OTHER)
    @DeleteMapping("/generation/{taskId}")
    public AjaxResult cancelGeneration(@PathVariable String taskId) {
        taskService.cancelGeneration(taskId);
        return AjaxResult.success("取消成功");
    }
}
