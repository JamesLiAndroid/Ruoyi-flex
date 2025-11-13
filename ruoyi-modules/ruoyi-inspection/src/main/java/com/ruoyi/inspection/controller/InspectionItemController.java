package com.ruoyi.inspection.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.ruoyi.common.core.core.domain.AjaxResult;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.web.core.BaseController;
import com.ruoyi.inspection.domain.bo.InspectionItemBo;
import com.ruoyi.inspection.domain.vo.InspectionItemVo;
import com.ruoyi.inspection.service.IInspectionItemService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 巡查项目管理Controller
 *
 * @author James (Developer Agent)
 * @date 2025-11-12
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/inspection/item")
public class InspectionItemController extends BaseController {

    @Resource
    private IInspectionItemService inspectionItemService;

    /**
     * 查询巡检点的所有巡查项目（按顺序号排序）
     *
     * @param pointId 巡检点ID
     * @return 巡查项目列表
     */
    @SaCheckPermission("inspection:item:list")
    @GetMapping("/list")
    public AjaxResult list(@RequestParam Long pointId) {
        List<InspectionItemVo> list = inspectionItemService.listByPointId(pointId);
        return success(list);
    }

    /**
     * 获取巡查项目详情
     *
     * @param itemId 项目ID
     * @return 巡查项目详情
     */
    @SaCheckPermission("inspection:item:query")
    @GetMapping("/{itemId}")
    public AjaxResult getInfo(@PathVariable Long itemId) {
        InspectionItemVo vo = inspectionItemService.getItemDetail(itemId);
        return success(vo);
    }

    /**
     * 新增巡查项目
     *
     * @param bo 巡查项目业务对象
     * @return 操作结果
     */
    @SaCheckPermission("inspection:item:add")
    @Log(title = "巡查项目管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Valid @RequestBody InspectionItemBo bo) {
        Long itemId = inspectionItemService.createItem(bo);
        return success(itemId);
    }

    /**
     * 修改巡查项目
     *
     * @param bo 巡查项目业务对象
     * @return 操作结果
     */
    @SaCheckPermission("inspection:item:edit")
    @Log(title = "巡查项目管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Valid @RequestBody InspectionItemBo bo) {
        return toAjax(inspectionItemService.updateItem(bo));
    }

    /**
     * 删除巡查项目
     *
     * @param itemIds 项目ID数组
     * @return 操作结果
     */
    @SaCheckPermission("inspection:item:remove")
    @Log(title = "巡查项目管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{itemIds}")
    public AjaxResult remove(@PathVariable Long[] itemIds) {
        return toAjax(inspectionItemService.deleteItems(itemIds));
    }

    /**
     * 上移巡查项目
     *
     * @param itemId 项目ID
     * @return 操作结果
     */
    @SaCheckPermission("inspection:item:edit")
    @Log(title = "巡查项目管理", businessType = BusinessType.UPDATE)
    @PutMapping("/moveUp/{itemId}")
    public AjaxResult moveUp(@PathVariable Long itemId) {
        return toAjax(inspectionItemService.moveUp(itemId));
    }

    /**
     * 下移巡查项目
     *
     * @param itemId 项目ID
     * @return 操作结果
     */
    @SaCheckPermission("inspection:item:edit")
    @Log(title = "巡查项目管理", businessType = BusinessType.UPDATE)
    @PutMapping("/moveDown/{itemId}")
    public AjaxResult moveDown(@PathVariable Long itemId) {
        return toAjax(inspectionItemService.moveDown(itemId));
    }

}
