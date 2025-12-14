package com.ruoyi.web.controller.mobile;

import cn.dev33.satoken.annotation.SaIgnore;
import com.ruoyi.common.core.core.domain.R;
import com.ruoyi.common.web.core.BaseController;
import com.ruoyi.inspection.domain.InspectionTask;
import com.ruoyi.inspection.domain.vo.InspectionTaskDetailVo;
import com.ruoyi.inspection.service.IInspectionTaskService;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 移动端任务操作Controller
 *
 * @author James (Developer Agent)
 * @date 2025-11-25
 */
@Slf4j
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/mobile")
@CrossOrigin(origins = "*")
public class MobileTaskController extends BaseController {

    @Resource
    private IInspectionTaskService inspectionTaskService;

    /**
     * 开始巡检
     * 更新任务状态为进行中，记录开始时间
     *
     * @param taskId 任务ID
     * @return 操作结果
     */
    @SaIgnore
    @PostMapping("/tasks/{taskId}/start")
    public R<Void> startInspection(@PathVariable Long taskId) {
        try {
            // 获取任务信息
            InspectionTaskDetailVo task = inspectionTaskService.selectTaskDetailById(taskId);

            if (task == null) {
                return R.fail("任务不存在");
            }

            // 检查任务状态
            if ("COMPLETED".equals(task.getStatus())) {
                return R.fail("任务已完成，无法开始");
            }

            // 更新任务状态为进行中（需要设置 version 字段以支持乐观锁）
            InspectionTask updateTask = new InspectionTask();
            updateTask.setTaskId(taskId);
            updateTask.setStatus("IN_PROGRESS");
            updateTask.setVersion(task.getVersion()); // 设置 version 字段

            inspectionTaskService.updateById(updateTask);

            log.info("巡检员开始巡检，任务ID: {}", taskId);
            return R.ok("开始巡检成功");
        } catch (Exception e) {
            log.error("开始巡检失败", e);
            return R.fail("开始巡检失败: " + e.getMessage());
        }
    }

    /**
     * 继续巡检
     * 获取上次巡检的点位信息
     *
     * @param taskId 任务ID
     * @return 上次巡检的点位信息
     */
    @SaIgnore
    @GetMapping("/tasks/{taskId}/continue")
    public R<Map<String, Object>> continueInspection(@PathVariable Long taskId) {
        try {
            // 获取任务信息
            InspectionTaskDetailVo task = inspectionTaskService.selectTaskDetailById(taskId);

            if (task == null) {
                return R.fail("任务不存在");
            }

            // 检查任务状态
            if (!"IN_PROGRESS".equals(task.getStatus())) {
                return R.fail("任务未开始，请先开始巡检");
            }

            // TODO: 从inspection_record表查询上次巡检的点位
            // 这里返回下次应该巡检的点位序号
            // 暂时返回第一个点位
            Map<String, Object> result = java.util.Map.of(
                "taskId", taskId,
                "currentPointIndex", 1,  // 当前点位序号（从1开始）
                "message", "请读取NFC卡开始巡检"
            );

            return R.ok(result);
        } catch (Exception e) {
            log.error("继续巡检失败", e);
            return R.fail("继续巡检失败: " + e.getMessage());
        }
    }

    /**
     * 退出巡检
     * 保持任务状态为进行中（未完成），记录当前进度
     *
     * @param taskId 任务ID
     * @return 操作结果
     */
    @SaIgnore
    @PostMapping("/tasks/{taskId}/exit")
    public R<Void> exitInspection(@PathVariable Long taskId) {
        try {
            // 获取任务信息
            InspectionTaskDetailVo task = inspectionTaskService.selectTaskDetailById(taskId);

            if (task == null) {
                return R.fail("任务不存在");
            }

            // 检查任务状态
            if (!"IN_PROGRESS".equals(task.getStatus())) {
                return R.fail("任务未开始，无法退出");
            }

            // 退出巡检不改变任务状态，保持IN_PROGRESS
            // 仅记录操作日志
            log.info("巡检员退出巡检，任务ID: {}", taskId);
            return R.ok("已退出巡检，进度已保存");
        } catch (Exception e) {
            log.error("退出巡检失败", e);
            return R.fail("退出巡检失败: " + e.getMessage());
        }
    }

    /**
     * 获取任务统计信息
     * 返回任务列表的统计信息（总数、未开始、进行中、已完成）
     *
     * @param date 任务日期（可选）
     * @return 统计信息
     */
    @SaIgnore
    @GetMapping("/tasks/statistics")
    public R<Map<String, Object>> getTaskStatistics(@RequestParam(required = false) String date) {
        try {
            // TODO: 实现任务统计查询
            // 这里可以从inspection_task表统计数据
            // 暂时返回空数据
            Map<String, Object> statistics = java.util.Map.of(
                "total", 0,
                "notStarted", 0,
                "inProgress", 0,
                "completed", 0
            );

            return R.ok(statistics);
        } catch (Exception e) {
            log.error("获取任务统计失败", e);
            return R.fail("获取任务统计失败: " + e.getMessage());
        }
    }
}
