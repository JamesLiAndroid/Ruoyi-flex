package com.ruoyi.inspection.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.ruoyi.common.core.core.domain.AjaxResult;
import com.ruoyi.common.core.core.domain.R;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.web.core.BaseController;
import com.ruoyi.inspection.domain.bo.BatchGenerateSlotBo;
import com.ruoyi.inspection.domain.bo.InspectionTimeSlotBo;
import com.ruoyi.inspection.domain.vo.InspectionTimeSlotVo;
import com.ruoyi.inspection.domain.vo.TimeSlotPreviewVo;
import com.ruoyi.inspection.service.IInspectionTimeSlotService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 时段信息管理Controller
 *
 * 提供时段信息相关的RESTful接口，包括：
 * - 时段信息CRUD操作
 * - 上移下移功能（顺序调整）
 * - 批量生成功能（核心功能）
 * - 跨天时段判断逻辑
 *
 * @author James (Developer Agent)
 * @date 2025-11-13
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/inspection/time-slot")
public class InspectionTimeSlotController extends BaseController {

    @Resource
    private IInspectionTimeSlotService timeSlotService;

    /**
     * 查询时段定义的所有时段信息（按顺序号排序）
     *
     * @param periodId 时段定义ID
     * @return 时段信息列表
     */
    @SaCheckPermission("inspection:time-slot:list")
    @GetMapping("/list")
    public R<List<InspectionTimeSlotVo>> list(@RequestParam Long periodId) {
        List<InspectionTimeSlotVo> list = timeSlotService.listSlotsByPeriodId(periodId);
        return R.ok(list);
    }

    /**
     * 查询时段定义的所有时段信息（包含详情）
     *
     * @param periodId 时段定义ID
     * @return 时段信息列表（包含跨天标识）
     */
    @SaCheckPermission("inspection:time-slot:list")
    @GetMapping("/list-detail")
    public R<List<InspectionTimeSlotVo>> listDetail(@RequestParam Long periodId) {
        List<InspectionTimeSlotVo> list = timeSlotService.listSlotsDetailByPeriodId(periodId);
        return R.ok(list);
    }

    /**
     * 获取时段信息详情
     *
     * @param slotId 时段信息ID
     * @return 时段信息详情
     */
    @SaCheckPermission("inspection:time-slot:query")
    @GetMapping("/{slotId}")
    public R<InspectionTimeSlotVo> getInfo(@PathVariable Long slotId) {
        InspectionTimeSlotVo vo = timeSlotService.getTimeSlotDetail(slotId);
        return R.ok(vo);
    }

    /**
     * 新增时段信息
     *
     * @param bo 时段信息业务对象
     * @return 操作结果
     */
    @SaCheckPermission("inspection:time-slot:add")
    @Log(title = "时段信息管理", businessType = BusinessType.INSERT)
    @PostMapping
    public R<Void> add(@Valid @RequestBody InspectionTimeSlotBo bo) {
        Long slotId = timeSlotService.createTimeSlot(bo);
        return R.ok("新增时段信息成功");
    }

    /**
     * 修改时段信息
     *
     * @param bo 时段信息业务对象
     * @return 操作结果
     */
    @SaCheckPermission("inspection:time-slot:edit")
    @Log(title = "时段信息管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<Void> edit(@Valid @RequestBody InspectionTimeSlotBo bo) {
        timeSlotService.updateTimeSlot(bo);
        return R.ok("修改时段信息成功");
    }

    /**
     * 删除时段信息
     *
     * @param slotId 时段信息ID
     * @return 操作结果
     */
    @SaCheckPermission("inspection:time-slot:remove")
    @Log(title = "时段信息管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{slotId}")
    public R<Void> remove(@PathVariable Long slotId) {
        timeSlotService.deleteTimeSlot(slotId);
        return R.ok("删除时段信息成功");
    }

    /**
     * 批量删除时段信息
     *
     * @param slotIds 时段信息ID列表
     * @return 操作结果
     */
    @SaCheckPermission("inspection:time-slot:remove")
    @Log(title = "时段信息管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/batch")
    public R<Void> batchRemove(@RequestBody List<Long> slotIds) {
        if (slotIds == null || slotIds.isEmpty()) {
            return R.fail("请选择要删除的数据");
        }
        timeSlotService.batchDeleteTimeSlot(slotIds);
        return R.ok("批量删除时段信息成功");
    }

    /**
     * 上移时段信息
     * 与上一个时段交换顺序号
     *
     * @param slotId 时段信息ID
     * @return 操作结果
     */
    @SaCheckPermission("inspection:time-slot:edit")
    @Log(title = "时段信息管理", businessType = BusinessType.UPDATE)
    @PutMapping("/{slotId}/move-up")
    public R<Void> moveUp(@PathVariable Long slotId) {
        timeSlotService.moveUp(slotId);
        return R.ok("上移成功");
    }

    /**
     * 下移时段信息
     * 与下一个时段交换顺序号
     *
     * @param slotId 时段信息ID
     * @return 操作结果
     */
    @SaCheckPermission("inspection:time-slot:edit")
    @Log(title = "时段信息管理", businessType = BusinessType.UPDATE)
    @PutMapping("/{slotId}/move-down")
    public R<Void> moveDown(@PathVariable Long slotId) {
        timeSlotService.moveDown(slotId);
        return R.ok("下移成功");
    }

    /**
     * 批量生成时段信息预览
     * 根据参数生成预览列表，不保存到数据库
     *
     * @param bo 批量生成参数
     * @return 预览列表
     */
    @SaCheckPermission("inspection:time-slot:add")
    @PostMapping("/batch-generate/preview")
    public R<List<TimeSlotPreviewVo>> batchGeneratePreview(@Valid @RequestBody BatchGenerateSlotBo bo) {
        List<TimeSlotPreviewVo> previews = timeSlotService.batchGeneratePreview(bo);
        return R.ok(previews);
    }

    /**
     * 批量生成时段信息并保存
     * 根据参数生成时段信息并保存到数据库
     *
     * @param bo 批量生成参数
     * @return 操作结果
     */
    @SaCheckPermission("inspection:time-slot:add")
    @Log(title = "时段信息管理", businessType = BusinessType.INSERT)
    @PostMapping("/batch-generate/save")
    public R<Void> batchGenerateSave(@Valid @RequestBody BatchGenerateSlotBo bo) {
        timeSlotService.batchGenerateSave(bo);
        return R.ok("批量生成时段信息成功");
    }

    /**
     * 获取下一个顺序号
     * 用于新增时段信息时自动生成顺序号
     *
     * @param periodId 时段定义ID
     * @return 下一个顺序号
     */
    @SaCheckPermission("inspection:time-slot:query")
    @GetMapping("/next-order-num")
    public R<Integer> getNextOrderNum(@RequestParam Long periodId) {
        Integer nextOrderNum = timeSlotService.getNextOrderNum(periodId);
        return R.ok(nextOrderNum);
    }

    /**
     * 检查顺序号是否唯一
     *
     * @param periodId 时段定义ID
     * @param orderNum 顺序号
     * @param excludeSlotId 排除的时段信息ID（修改时排除自身）
     * @return 是否唯一
     */
    @SaCheckPermission("inspection:time-slot:query")
    @GetMapping("/check-order-num-unique")
    public R<Boolean> checkOrderNumUnique(
            @RequestParam Long periodId,
            @RequestParam Integer orderNum,
            @RequestParam(required = false) Long excludeSlotId) {
        boolean unique = timeSlotService.isOrderNumUnique(periodId, orderNum, excludeSlotId);
        return R.ok(unique);
    }

    /**
     * 验证时段信息
     * 校验时段信息的合法性（跨天逻辑等）
     *
     * @param bo 时段信息业务对象
     * @return 验证结果
     */
    @SaCheckPermission("inspection:time-slot:query")
    @PostMapping("/validate")
    public R<Void> validateTimeSlot(@Valid @RequestBody InspectionTimeSlotBo bo) {
        timeSlotService.validateTimeSlot(bo);
        return R.ok("验证通过");
    }

    /**
     * 判断是否为跨天时段
     *
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 是否跨天
     */
    @SaCheckPermission("inspection:time-slot:query")
    @GetMapping("/is-cross-day")
    public R<Boolean> isCrossDaySlot(
            @RequestParam String startTime,
            @RequestParam String endTime) {
        boolean isCrossDay = timeSlotService.isCrossDaySlot(startTime, endTime);
        return R.ok(isCrossDay);
    }

    /**
     * 统计时段信息数量（按时段定义）
     *
     * @param periodId 时段定义ID
     * @return 时段信息数量
     */
    @SaCheckPermission("inspection:time-slot:query")
    @GetMapping("/count-by-period")
    public R<Long> countByPeriodId(@RequestParam Long periodId) {
        long count = timeSlotService.countSlotsByPeriodId(periodId);
        return R.ok(count);
    }

    /**
     * 统计跨天时段数量（按时段定义）
     *
     * @param periodId 时段定义ID
     * @return 跨天时段数量
     */
    @SaCheckPermission("inspection:time-slot:query")
    @GetMapping("/count-cross-day-by-period")
    public R<Integer> countCrossDaySlots(@RequestParam Long periodId) {
        int count = timeSlotService.countCrossDaySlots(periodId);
        return R.ok(count);
    }

    /**
     * 统计非跨天时段数量（按时段定义）
     *
     * @param periodId 时段定义ID
     * @return 非跨天时段数量
     */
    @SaCheckPermission("inspection:time-slot:query")
    @GetMapping("/count-non-cross-day-by-period")
    public R<Integer> countNonCrossDaySlots(@RequestParam Long periodId) {
        int count = timeSlotService.countNonCrossDaySlots(periodId);
        return R.ok(count);
    }

}
