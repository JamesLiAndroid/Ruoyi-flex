package com.ruoyi.inspection.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.ruoyi.common.core.core.domain.AjaxResult;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.orm.core.page.TableDataInfo;
import com.ruoyi.common.web.core.BaseController;
import com.ruoyi.inspection.domain.bo.InspectionRouteBo;
import com.ruoyi.inspection.domain.bo.PointSearchBo;
import com.ruoyi.inspection.domain.bo.RoutePointBo;
import com.ruoyi.inspection.domain.vo.InspectionRouteVo;
import com.ruoyi.inspection.domain.vo.PointSearchVo;
import com.ruoyi.inspection.service.IInspectionPointService;
import com.ruoyi.inspection.service.IInspectionRouteService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 巡检路线管理Controller
 *
 * @author James (Developer Agent)
 * @date 2025-11-18
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/inspection/route")
public class InspectionRouteController extends BaseController {

    @Resource
    private IInspectionRouteService routeService;

    @Resource
    private IInspectionPointService pointService;

    /**
     * 查询路线列表
     */
    @SaCheckPermission("inspection:route:list")
    @GetMapping("/list")
    public TableDataInfo<InspectionRouteVo> list(InspectionRouteBo bo) {
        return routeService.selectRoutePage(bo);
    }

    /**
     * 查询路线详情
     */
    @SaCheckPermission("inspection:route:query")
    @GetMapping("/{routeId}")
    public AjaxResult getInfo(@PathVariable Long routeId) {
        InspectionRouteVo vo = routeService.selectRouteById(routeId);
        return AjaxResult.success(vo);
    }

    /**
     * 新增路线
     */
    @SaCheckPermission("inspection:route:add")
    @Log(title = "巡检路线", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Valid @RequestBody InspectionRouteBo bo) {
        boolean inserted = routeService.insertRoute(bo);
        if (!inserted) {
            return AjaxResult.error("新增路线失败！");
        }
        return AjaxResult.success("新增成功");
    }

    /**
     * 修改路线
     */
    @SaCheckPermission("inspection:route:edit")
    @Log(title = "巡检路线", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Valid @RequestBody InspectionRouteBo bo) {
        Boolean updated = routeService.updateRoute(bo);
        if (!updated) {
            return AjaxResult.error("修改路线失败！");
        }
        return AjaxResult.success("修改成功");
    }

    /**
     * 删除路线
     */
    @SaCheckPermission("inspection:route:remove")
    @Log(title = "巡检路线", businessType = BusinessType.DELETE)
    @DeleteMapping("/{routeIds}")
    public AjaxResult remove(@PathVariable Long[] routeIds) {
        boolean deleted = routeService.deleteRouteByIds(routeIds);
        if (!deleted) {
            return AjaxResult.error("删除路线失败！");
        }
        return AjaxResult.success("删除成功");
    }

    /**
     * 添加点位到路线
     */
    @SaCheckPermission("inspection:route:edit")
    @PostMapping("/{routeId}/points")
    public AjaxResult addPoints(@PathVariable Long routeId, @RequestBody List<RoutePointBo> points) {
        boolean success = routeService.addPointsToRoute(routeId, points);
        if (!success) {
            return AjaxResult.error("添加点位失败！");
        }
        return AjaxResult.success("添加成功");
    }

    /**
     * 移除点位
     */
    @SaCheckPermission("inspection:route:edit")
    @DeleteMapping("/{routeId}/points/{pointId}")
    public AjaxResult removePoint(@PathVariable Long routeId, @PathVariable Long pointId) {
        boolean success = routeService.removePointFromRoute(routeId, pointId);
        if (!success) {
            return AjaxResult.error("移除点位失败！");
        }
        return AjaxResult.success("移除成功");
    }

    /**
     * 点位上移
     */
    @SaCheckPermission("inspection:route:edit")
    @PutMapping("/points/{routePointId}/move-up")
    public AjaxResult moveUp(@PathVariable Long routePointId) {
        boolean success = routeService.movePointUp(routePointId);
        if (!success) {
            return AjaxResult.error("上移失败！");
        }
        return AjaxResult.success("上移成功");
    }

    /**
     * 点位下移
     */
    @SaCheckPermission("inspection:route:edit")
    @PutMapping("/points/{routePointId}/move-down")
    public AjaxResult moveDown(@PathVariable Long routePointId) {
        boolean success = routeService.movePointDown(routePointId);
        if (!success) {
            return AjaxResult.error("下移失败！");
        }
        return AjaxResult.success("下移成功");
    }

    /**
     * 批量更新点位顺序
     */
    @SaCheckPermission("inspection:route:edit")
    @PutMapping("/{routeId}/points/reorder")
    public AjaxResult reorder(@PathVariable Long routeId, @RequestBody List<RoutePointBo> points) {
        boolean success = routeService.updatePointsOrder(routeId, points);
        if (!success) {
            return AjaxResult.error("更新顺序失败！");
        }
        return AjaxResult.success("更新成功");
    }

    /**
     * 搜索巡检点（用于路线配置）
     * <p>支持多条件组合搜索：
     * <ul>
     *   <li>点位编号（模糊搜索）</li>
     *   <li>点位名称（模糊搜索）</li>
     *   <li>卡ID（精确搜索）</li>
     *   <li>卡编号（模糊搜索）</li>
     *   <li>设备类型（精确匹配）</li>
     *   <li>所属部门（精确匹配）</li>
     * </ul>
     */
    @SaCheckPermission("inspection:route:edit")
    @PostMapping("/point/search")
    public TableDataInfo<PointSearchVo> searchPoints(@RequestBody PointSearchBo bo) {
        return pointService.searchPoints(bo);
    }
}
