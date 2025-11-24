package com.ruoyi.inspection.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.ruoyi.common.core.core.domain.AjaxResult;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.utils.LoginHelper;
import com.ruoyi.common.web.core.BaseController;
import com.ruoyi.inspection.domain.vo.LockCountExceptionVo;
import com.ruoyi.inspection.domain.vo.PointLockStatusVo;
import com.ruoyi.inspection.domain.vo.RouteLockStatusVo;
import com.ruoyi.inspection.service.IRouteLockService;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 路线锁定管理Controller
 *
 * @author James (Developer Agent)
 * @date 2025-11-21
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/inspection/route/lock")
public class RouteLockController extends BaseController {

    @Resource
    private IRouteLockService lockService;

    /**
     * 查询路线锁定状态
     */
    @SaCheckPermission("inspection:route:query")
    @GetMapping("/{routeId}/status")
    public AjaxResult getLockStatus(@PathVariable Long routeId) {
        RouteLockStatusVo statusVo = lockService.getRouteLockStatus(routeId);
        return AjaxResult.success(statusVo);
    }

    /**
     * 批量查询路线锁定状态
     */
    @SaCheckPermission("inspection:route:query")
    @PostMapping("/batch-status")
    public AjaxResult batchGetLockStatus(@RequestBody List<Long> routeIds) {
        List<RouteLockStatusVo> statusList = lockService.batchGetRouteLockStatus(routeIds);
        return AjaxResult.success(statusList);
    }

    /**
     * 查询点位锁定状态
     */
    @SaCheckPermission("inspection:point:query")
    @GetMapping("/point/{pointId}/status")
    public AjaxResult getPointLockStatus(@PathVariable Long pointId) {
        PointLockStatusVo statusVo = lockService.getPointLockStatus(pointId);
        return AjaxResult.success(statusVo);
    }

    /**
     * 手动锁定路线（管理员工具）
     */
    @SaCheckPermission("inspection:route:lock")
    @Log(title = "手动锁定路线", businessType = BusinessType.UPDATE)
    @PostMapping("/{routeId}/manual-lock")
    public AjaxResult manualLock(@PathVariable Long routeId, @RequestBody Map<String, String> params) {
        String reason = params.getOrDefault("reason", "管理员手动锁定");
        Long operator = LoginHelper.getUserId();

        boolean success = lockService.manualLockRoute(routeId, reason, operator);
        if (!success) {
            return AjaxResult.error("锁定失败");
        }
        return AjaxResult.success("锁定成功");
    }

    /**
     * 手动解锁路线（管理员工具）
     */
    @SaCheckPermission("inspection:route:lock")
    @Log(title = "手动解锁路线", businessType = BusinessType.UPDATE)
    @PostMapping("/{routeId}/manual-unlock")
    public AjaxResult manualUnlock(@PathVariable Long routeId, @RequestBody Map<String, String> params) {
        String reason = params.getOrDefault("reason", "管理员手动解锁");
        Long operator = LoginHelper.getUserId();

        boolean success = lockService.manualUnlockRoute(routeId, reason, operator);
        if (!success) {
            return AjaxResult.error("解锁失败");
        }
        return AjaxResult.success("解锁成功");
    }

    /**
     * 查询lock_count异常的路线
     */
    @SaCheckPermission("inspection:route:query")
    @GetMapping("/exceptions")
    public AjaxResult findExceptions() {
        List<LockCountExceptionVo> exceptions = lockService.findLockCountExceptions();
        return AjaxResult.success(exceptions);
    }

    /**
     * 修复所有lock_count异常（管理员工具）
     */
    @SaCheckPermission("inspection:route:lock")
    @Log(title = "修复锁定计数异常", businessType = BusinessType.UPDATE)
    @PostMapping("/fix-all")
    public AjaxResult fixAll() {
        int fixedCount = lockService.fixAllLockCounts();
        return AjaxResult.success("修复完成，共修复" + fixedCount + "条路线");
    }

    /**
     * 检查路线是否已锁定
     */
    @SaCheckPermission("inspection:route:query")
    @GetMapping("/{routeId}/is-locked")
    public AjaxResult isLocked(@PathVariable Long routeId) {
        boolean locked = lockService.isRouteLocked(routeId);
        return AjaxResult.success(locked);
    }

    /**
     * 检查点位是否被锁定路线引用
     */
    @SaCheckPermission("inspection:point:query")
    @GetMapping("/point/{pointId}/is-locked")
    public AjaxResult isPointLocked(@PathVariable Long pointId) {
        boolean locked = lockService.isPointLocked(pointId);
        return AjaxResult.success(locked);
    }
}
