package com.ruoyi.inspection.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.ruoyi.common.core.core.domain.AjaxResult;
import com.ruoyi.common.core.core.domain.R;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.orm.core.page.PageQuery;
import com.ruoyi.common.orm.core.page.TableDataInfo;
import com.ruoyi.common.web.core.BaseController;
import com.ruoyi.inspection.domain.bo.InspectionTimePeriodBo;
import com.ruoyi.inspection.domain.vo.InspectionTimePeriodVo;
import com.ruoyi.inspection.service.IInspectionTimePeriodService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 时段定义管理Controller
 *
 * 提供时段定义相关的RESTful接口，包括：
 * - 时段定义CRUD操作
 * - 分页查询、条件查询
 * - 删除保护（引用检查）
 * - 数据字典集成
 *
 * @author James (Developer Agent)
 * @date 2025-11-13
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/inspection/time-period")
public class InspectionTimePeriodController extends BaseController {

    @Resource
    private IInspectionTimePeriodService timePeriodService;

    /**
     * 查询时段定义列表（分页）
     *
     * @param pageQuery 分页查询参数
     * @param periodName 时段名称（可选，模糊查询）
     * @param periodCategory 时段类别（可选）
     * @param beginCreateTime 开始创建时间（可选，格式：yyyy-MM-dd）
     * @param endCreateTime 结束创建时间（可选，格式：yyyy-MM-dd）
     * @return 分页结果
     */
    @SaCheckPermission("inspection:time-period:list")
    @GetMapping("/list")
    public TableDataInfo<InspectionTimePeriodVo> list(PageQuery pageQuery,
                                                      @RequestParam(required = false) String periodName,
                                                      @RequestParam(required = false) String periodCategory,
                                                      @RequestParam(required = false) String beginCreateTime,
                                                      @RequestParam(required = false) String endCreateTime) {
        return timePeriodService.listTimePeriods(pageQuery, periodName, periodCategory, beginCreateTime, endCreateTime);
    }

    /**
     * 查询所有时段定义（不分页）
     *
     * @param periodName 时段名称（可选，模糊查询）
     * @param periodCategory 时段类别（可选）
     * @return 时段定义列表
     */
    @SaCheckPermission("inspection:time-period:list")
    @GetMapping("/list-all")
    public R<List<InspectionTimePeriodVo>> listAll(
            @RequestParam(required = false) String periodName,
            @RequestParam(required = false) String periodCategory) {
        List<InspectionTimePeriodVo> list = timePeriodService.listAllTimePeriods(periodName, periodCategory);
        return R.ok(list);
    }

    /**
     * 获取时段定义详情
     *
     * @param periodId 时段定义ID
     * @return 时段定义详情（包含时段信息列表）
     */
    @SaCheckPermission("inspection:time-period:query")
    @GetMapping("/{periodId}")
    public R<InspectionTimePeriodVo> getInfo(@PathVariable Long periodId) {
        InspectionTimePeriodVo vo = timePeriodService.getTimePeriodDetail(periodId);
        return R.ok(vo);
    }

    /**
     * 获取时段定义基本信息
     *
     * @param periodId 时段定义ID
     * @return 时段定义基本信息（不包含时段信息列表）
     */
    @SaCheckPermission("inspection:time-period:query")
    @GetMapping("/{periodId}/basic")
    public R<InspectionTimePeriodVo> getBasicInfo(@PathVariable Long periodId) {
        InspectionTimePeriodVo vo = timePeriodService.getTimePeriodBasic(periodId);
        return R.ok(vo);
    }

    /**
     * 新增时段定义
     *
     * @param bo 时段定义业务对象
     * @return 操作结果
     */
    @SaCheckPermission("inspection:time-period:add")
    @Log(title = "时段定义管理", businessType = BusinessType.INSERT)
    @PostMapping
    public R<Void> add(@Valid @RequestBody InspectionTimePeriodBo bo) {
        Long periodId = timePeriodService.createTimePeriod(bo);
        return R.ok("新增时段定义成功");
    }

    /**
     * 修改时段定义
     *
     * @param bo 时段定义业务对象
     * @return 操作结果
     */
    @SaCheckPermission("inspection:time-period:edit")
    @Log(title = "时段定义管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<Void> edit(@Valid @RequestBody InspectionTimePeriodBo bo) {
        timePeriodService.updateTimePeriod(bo);
        return R.ok("修改时段定义成功");
    }

    /**
     * 删除时段定义
     *
     * @param periodId 时段定义ID
     * @return 操作结果
     */
    @SaCheckPermission("inspection:time-period:remove")
    @Log(title = "时段定义管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{periodId}")
    public R<Void> remove(@PathVariable Long periodId) {
        timePeriodService.deleteTimePeriod(periodId);
        return R.ok("删除时段定义成功");
    }

    /**
     * 批量删除时段定义
     *
     * @param periodIds 时段定义ID列表
     * @return 操作结果
     */
    @SaCheckPermission("inspection:time-period:remove")
    @Log(title = "时段定义管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/batch")
    public R<Void> batchRemove(@RequestBody List<Long> periodIds) {
        if (periodIds == null || periodIds.isEmpty()) {
            return R.fail("请选择要删除的数据");
        }
        timePeriodService.batchDeleteTimePeriod(periodIds);
        return R.ok("批量删除时段定义成功");
    }

    /**
     * 查询时段定义的引用信息
     *
     * @param periodId 时段定义ID
     * @return 引用的巡检周期列表
     */
    @SaCheckPermission("inspection:time-period:query")
    @GetMapping("/{periodId}/references")
    public R<List<String>> getReferences(@PathVariable Long periodId) {
        List<String> cycleNames = timePeriodService.getReferencedCycles(periodId);
        return R.ok(cycleNames);
    }

    /**
     * 检查时段名称是否唯一
     *
     * @param periodName 时段名称
     * @param excludePeriodId 排除的时段定义ID（修改时排除自身）
     * @return 是否唯一
     */
    @SaCheckPermission("inspection:time-period:query")
    @GetMapping("/check-name-unique")
    public R<Boolean> checkNameUnique(
            @RequestParam String periodName,
            @RequestParam(required = false) Long excludePeriodId) {
        boolean unique = timePeriodService.isPeriodNameUnique(periodName, excludePeriodId);
        return R.ok(unique);
    }

    /**
     * 获取时段类别列表
     *
     * @return 时段类别列表（数据字典）
     */
    @SaCheckPermission("inspection:time-period:query")
    @GetMapping("/categories")
    public R<List<String>> getCategories() {
        List<String> categories = timePeriodService.getPeriodCategories();
        return R.ok(categories);
    }

    /**
     * 获取时段定义统计信息
     *
     * @param periodId 时段定义ID
     * @return 统计信息
     */
    @SaCheckPermission("inspection:time-period:query")
    @GetMapping("/{periodId}/statistics")
    public R<InspectionTimePeriodVo> getStatistics(@PathVariable Long periodId) {
        InspectionTimePeriodVo vo = timePeriodService.getTimePeriodStatistics(periodId);
        return R.ok(vo);
    }

    /**
     * 刷新缓存
     *
     * @return 操作结果
     */
    @SaCheckPermission("inspection:time-period:edit")
    @PutMapping("/refresh-cache")
    public R<Void> refreshCache() {
        timePeriodService.refreshCache();
        return R.ok("刷新缓存成功");
    }

    /**
     * 清理缓存
     *
     * @return 操作结果
     */
    @SaCheckPermission("inspection:time-period:edit")
    @DeleteMapping("/clear-cache")
    public R<Void> clearCache() {
        timePeriodService.clearCache();
        return R.ok("清理缓存成功");
    }
}
