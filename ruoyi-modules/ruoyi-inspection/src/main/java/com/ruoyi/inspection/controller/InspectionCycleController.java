package com.ruoyi.inspection.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.ruoyi.common.core.core.domain.R;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.orm.core.page.PageQuery;
import com.ruoyi.common.orm.core.page.TableDataInfo;
import com.ruoyi.common.web.core.BaseController;
import com.ruoyi.inspection.domain.bo.InspectionCycleBo;
import com.ruoyi.inspection.domain.bo.CyclePreviewBo;
import com.ruoyi.inspection.domain.vo.InspectionCycleVo;
import com.ruoyi.inspection.domain.vo.CyclePreviewVo;
import com.ruoyi.inspection.service.IInspectionCycleService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 巡检周期管理Controller
 *
 * 提供巡检周期相关的RESTful接口，包括：
 * - 周期CRUD操作
 * - 分页查询、条件查询
 * - 删除保护（引用检查）
 * - 锁定机制（lock/unlock）
 * - 数据字典集成
 *
 * @author James (Developer Agent)
 * @date 2025-11-16
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/inspection/cycle")
public class InspectionCycleController extends BaseController {

    @Resource
    private IInspectionCycleService cycleService;

    /**
     * 查询巡检周期列表（分页）
     *
     * @param pageQuery 分页查询参数
     * @param cycleName 周期名称（可选，模糊查询）
     * @param cycleType 周期类型（可选）
     * @param deptId 部门ID（可选）
     * @param isEnabled 是否启用（可选）
     * @param beginCreateTime 开始创建时间（可选，格式：yyyy-MM-dd）
     * @param endCreateTime 结束创建时间（可选，格式：yyyy-MM-dd）
     * @return 分页结果
     */
    @SaCheckPermission("inspection:cycle:list")
    @GetMapping("/list")
    public TableDataInfo<InspectionCycleVo> list(PageQuery pageQuery,
                                                 @RequestParam(required = false) String cycleName,
                                                 @RequestParam(required = false) String cycleType,
                                                 @RequestParam(required = false) Long deptId,
                                                 @RequestParam(required = false) Integer isEnabled,
                                                 @RequestParam(required = false) String beginCreateTime,
                                                 @RequestParam(required = false) String endCreateTime) {
        return cycleService.listCycles(pageQuery, cycleName, cycleType, deptId, isEnabled, beginCreateTime, endCreateTime);
    }

    /**
     * 查询所有巡检周期（不分页）
     *
     * @param cycleName 周期名称（可选，模糊查询）
     * @param cycleType 周期类型（可选）
     * @param isEnabled 是否启用（可选）
     * @return 周期列表
     */
    @SaCheckPermission("inspection:cycle:list")
    @GetMapping("/list-all")
    public R<List<InspectionCycleVo>> listAll(
            @RequestParam(required = false) String cycleName,
            @RequestParam(required = false) String cycleType,
            @RequestParam(required = false) Integer isEnabled) {
        List<InspectionCycleVo> list = cycleService.listAllCycles(cycleName, cycleType, isEnabled);
        return R.ok(list);
    }

    /**
     * 获取周期详情
     *
     * @param cycleId 周期ID
     * @return 周期详情（包含时段定义信息）
     */
    @SaCheckPermission("inspection:cycle:query")
    @GetMapping("/{cycleId}")
    public R<InspectionCycleVo> getInfo(@PathVariable Long cycleId) {
        InspectionCycleVo vo = cycleService.getCycleDetail(cycleId);
        return R.ok(vo);
    }

    /**
     * 获取周期基本信息
     *
     * @param cycleId 周期ID
     * @return 周期基本信息（不包含关联信息）
     */
    @SaCheckPermission("inspection:cycle:query")
    @GetMapping("/{cycleId}/basic")
    public R<InspectionCycleVo> getBasicInfo(@PathVariable Long cycleId) {
        InspectionCycleVo vo = cycleService.getCycleBasic(cycleId);
        return R.ok(vo);
    }

    /**
     * 新增巡检周期
     *
     * @param bo 周期业务对象
     * @return 操作结果
     */
    @SaCheckPermission("inspection:cycle:add")
    @Log(title = "巡检周期管理", businessType = BusinessType.INSERT)
    @PostMapping
    public R<Void> add(@Valid @RequestBody InspectionCycleBo bo) {
        Long cycleId = cycleService.createCycle(bo);
        return R.ok("新增周期成功");
    }

    /**
     * 修改巡检周期
     *
     * @param bo 周期业务对象
     * @return 操作结果
     */
    @SaCheckPermission("inspection:cycle:edit")
    @Log(title = "巡检周期管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<Void> edit(@Valid @RequestBody InspectionCycleBo bo) {
        cycleService.updateCycle(bo);
        return R.ok("修改周期成功");
    }

    /**
     * 删除巡检周期
     *
     * @param cycleId 周期ID
     * @return 操作结果
     */
    @SaCheckPermission("inspection:cycle:remove")
    @Log(title = "巡检周期管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{cycleId}")
    public R<Void> remove(@PathVariable Long cycleId) {
        cycleService.deleteCycle(cycleId);
        return R.ok("删除周期成功");
    }

    /**
     * 批量删除巡检周期
     *
     * @param cycleIds 周期ID列表
     * @return 操作结果
     */
    @SaCheckPermission("inspection:cycle:remove")
    @Log(title = "巡检周期管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/batch")
    public R<Void> batchRemove(@RequestBody List<Long> cycleIds) {
        if (cycleIds == null || cycleIds.isEmpty()) {
            return R.fail("请选择要删除的数据");
        }
        cycleService.batchDeleteCycles(cycleIds);
        return R.ok("批量删除周期成功");
    }

    /**
     * 查询周期引用的任务列表
     *
     * @param cycleId 周期ID
     * @return 任务名称列表
     */
    @SaCheckPermission("inspection:cycle:query")
    @GetMapping("/{cycleId}/references")
    public R<List<String>> getReferences(@PathVariable Long cycleId) {
        List<String> taskNames = cycleService.getReferencedTasks(cycleId);
        return R.ok(taskNames);
    }

    /**
     * 检查周期名称是否唯一
     *
     * @param cycleName 周期名称
     * @param excludeCycleId 排除的周期ID（修改时排除自身）
     * @return 是否唯一
     */
    @SaCheckPermission("inspection:cycle:query")
    @GetMapping("/check-name-unique")
    public R<Boolean> checkNameUnique(
            @RequestParam String cycleName,
            @RequestParam(required = false) Long excludeCycleId) {
        boolean unique = cycleService.isCycleNameUnique(cycleName, excludeCycleId);
        return R.ok(unique);
    }

    /**
     * 获取周期锁定状态
     *
     * @param cycleId 周期ID
     * @return 锁定状态信息
     */
    @SaCheckPermission("inspection:cycle:query")
    @GetMapping("/{cycleId}/lock-status")
    public R<InspectionCycleVo> getLockStatus(@PathVariable Long cycleId) {
        InspectionCycleVo vo = cycleService.getLockStatus(cycleId);
        return R.ok(vo);
    }

    /**
     * 预览巡检周期执行日期
     * 根据周期配置计算未来的执行日期列表
     *
     * @param cycleId 周期ID
     * @param previewCount 预览数量（默认10，最大100）
     * @return 预览结果（包含周期配置信息和执行日期列表）
     */
    @SaCheckPermission("inspection:cycle:query")
    @Log(title = "巡检周期管理", businessType = BusinessType.OTHER)
    @PostMapping("/{cycleId}/preview")
    public R<CyclePreviewVo> preview(@PathVariable Long cycleId,
                                    @RequestParam(required = false, defaultValue = "10") Integer previewCount) {
        CyclePreviewVo result = cycleService.previewCycle(cycleId, previewCount);
        return R.ok(result);
    }

    /**
     * 切换周期启用状态
     *
     * @param cycleId 周期ID
     * @param isEnabled 启用状态
     * @param version 版本号（乐观锁）
     * @return 操作结果
     */
    @SaCheckPermission("inspection:cycle:edit")
    @Log(title = "巡检周期管理", businessType = BusinessType.UPDATE)
    @PutMapping("/{cycleId}/toggle-status")
    public R<Void> toggleStatus(@PathVariable Long cycleId,
                               @RequestParam Integer isEnabled,
                               @RequestParam Integer version) {
        cycleService.toggleStatus(cycleId, isEnabled, version);
        return R.ok("切换状态成功");
    }

    /**
     * 获取周期类型列表
     *
     * @return 周期类型列表（数据字典）
     */
    @SaCheckPermission("inspection:cycle:query")
    @GetMapping("/types")
    public R<List<String>> getTypes() {
        List<String> types = cycleService.getCycleTypes();
        return R.ok(types);
    }

    /**
     * 增加周期锁定计数
     * 任务生成引擎调用此接口锁定周期配置
     *
     * @param cycleId 周期ID
     * @param version 版本号（乐观锁）
     * @return 操作结果
     */
    @SaCheckPermission("inspection:cycle:edit")
    @Log(title = "巡检周期管理", businessType = BusinessType.UPDATE)
    @PutMapping("/{cycleId}/lock")
    public R<Void> lockCycle(@PathVariable Long cycleId, @RequestParam Integer version) {
        boolean success = cycleService.lockCycle(cycleId, version);
        if (success) {
            return R.ok("锁定成功");
        } else {
            return R.fail("锁定失败，可能版本不匹配");
        }
    }

    /**
     * 减少周期锁定计数
     * 任务完成或删除时调用此接口解锁周期配置
     *
     * @param cycleId 周期ID
     * @param version 版本号（乐观锁）
     * @return 操作结果
     */
    @SaCheckPermission("inspection:cycle:edit")
    @Log(title = "巡检周期管理", businessType = BusinessType.UPDATE)
    @PutMapping("/{cycleId}/unlock")
    public R<Void> unlockCycle(@PathVariable Long cycleId, @RequestParam Integer version) {
        boolean success = cycleService.unlockCycle(cycleId, version);
        if (success) {
            return R.ok("解锁成功");
        } else {
            return R.fail("解锁失败，可能版本不匹配");
        }
    }

    /**
     * 获取周期统计信息
     *
     * @param cycleId 周期ID
     * @return 统计信息
     */
    @SaCheckPermission("inspection:cycle:query")
    @GetMapping("/{cycleId}/statistics")
    public R<InspectionCycleVo> getStatistics(@PathVariable Long cycleId) {
        InspectionCycleVo vo = cycleService.getLockStatus(cycleId);
        return R.ok(vo);
    }

    /**
     * 刷新缓存
     *
     * @return 操作结果
     */
    @SaCheckPermission("inspection:cycle:edit")
    @PutMapping("/refresh-cache")
    public R<Void> refreshCache() {
        cycleService.refreshCache();
        return R.ok("刷新缓存成功");
    }

    /**
     * 清理缓存
     *
     * @return 操作结果
     */
    @SaCheckPermission("inspection:cycle:edit")
    @DeleteMapping("/clear-cache")
    public R<Void> clearCache() {
        cycleService.clearCache();
        return R.ok("清理缓存成功");
    }
}
