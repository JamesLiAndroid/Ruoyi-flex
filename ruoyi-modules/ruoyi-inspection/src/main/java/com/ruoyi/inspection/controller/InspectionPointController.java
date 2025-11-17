package com.ruoyi.inspection.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.ruoyi.common.core.core.domain.AjaxResult;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.orm.core.page.TableDataInfo;
import com.ruoyi.common.web.core.BaseController;
import org.springframework.web.bind.annotation.CrossOrigin;
import com.ruoyi.inspection.domain.bo.InspectionPointBo;
import com.ruoyi.inspection.domain.bo.QrcodeBatchGenerateBo;
import com.ruoyi.inspection.domain.vo.ImportResult;
import com.ruoyi.inspection.domain.vo.InspectionPointVo;
import com.ruoyi.inspection.domain.vo.QrcodeBatchTaskVo;
import com.ruoyi.inspection.service.IInspectionPointService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 巡检点位管理Controller
 *
 * @author James (Developer Agent)
 * @date 2025-11-10
 */
@Validated
@RequiredArgsConstructor
@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/inspection/point")
public class InspectionPointController extends BaseController {

    @Resource
    private IInspectionPointService inspectionPointService;

    /**
     * 查询巡检点位列表
     *
     * @param bo 查询参数
     * @return 巡检点位分页列表
     */
    @SaCheckPermission("inspection:point:list")
    @GetMapping("/list")
    public TableDataInfo<InspectionPointVo> list(InspectionPointBo bo) {
        return inspectionPointService.selectPointPage(bo);
    }

    /**
     * 导出巡检点位列表（使用EasyExcel）
     *
     * @param response 响应对象
     * @param bo 查询参数
     */
    @Log(title = "巡检点位管理", businessType = BusinessType.EXPORT)
    @SaCheckPermission("inspection:point:export")
    @PostMapping("/export")
    public void export(HttpServletResponse response, InspectionPointBo bo) {
        inspectionPointService.exportPoints(bo, response);
    }

    /**
     * 下载巡检点位导入模板
     *
     * @param response 响应对象
     */
    @Log(title = "巡检点位管理", businessType = BusinessType.EXPORT)
    @SaCheckPermission("inspection:point:import")
    @GetMapping("/import/template")
    public void downloadTemplate(HttpServletResponse response) {
        inspectionPointService.downloadImportTemplate(response);
    }

    /**
     * 导入巡检点位数据
     *
     * @param file 上传的Excel文件
     * @return 导入结果
     */
    @Log(title = "巡检点位管理", businessType = BusinessType.IMPORT)
    @SaCheckPermission("inspection:point:import")
    @PostMapping("/import")
    public AjaxResult importData(@RequestParam("file") MultipartFile file) {
        ImportResult result = inspectionPointService.importPoints(file);

        if (result.hasErrors()) {
            // 有错误时返回错误信息
            return AjaxResult.warn(result.getErrorSummary(), result);
        } else {
            // 全部成功
            return AjaxResult.success(result.getErrorSummary(), result);
        }
    }

    /**
     * 导出导入失败的记录
     *
     * @param response 响应对象
     * @return 操作结果
     */
    @Log(title = "巡检点位管理", businessType = BusinessType.EXPORT)
    @SaCheckPermission("inspection:point:import")
    @PostMapping("/import/failure")
    public void exportFailure(HttpServletResponse response, @RequestBody ImportResult importResult) {
        inspectionPointService.exportFailureRecords(importResult, response);
    }

    /**
     * 获取巡检点位详情
     *
     * @param pointId 点位ID
     * @return 巡检点位详情
     */
    @SaCheckPermission("inspection:point:query")
    @GetMapping("/{pointId}")
    public AjaxResult getInfo(@PathVariable Long pointId) {
        InspectionPointVo vo = inspectionPointService.selectPointById(pointId);
        return success(vo);
    }

    /**
     * 新增巡检点位
     *
     * @param bo 巡检点位业务对象
     * @return 操作结果
     */
    @SaCheckPermission("inspection:point:add")
    @Log(title = "巡检点位管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Valid @RequestBody InspectionPointBo bo) {
        return toAjax(inspectionPointService.insertPoint(bo));
    }

    /**
     * 修改巡检点位
     *
     * @param bo 巡检点位业务对象
     * @return 操作结果
     */
    @SaCheckPermission("inspection:point:edit")
    @Log(title = "巡检点位管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Valid @RequestBody InspectionPointBo bo) {
        return toAjax(inspectionPointService.updatePoint(bo));
    }

    /**
     * 删除巡检点位
     *
     * @param pointIds 点位ID数组
     * @return 操作结果
     */
    @SaCheckPermission("inspection:point:remove")
    @Log(title = "巡检点位管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{pointIds}")
    public AjaxResult remove(@PathVariable Long[] pointIds) {
        return toAjax(inspectionPointService.deletePointByIds(pointIds));
    }

    /**
     * 获取单个点位二维码(Base64编码)
     *
     * @param pointId 点位ID
     * @return 二维码Base64字符串
     */
    @SaCheckPermission("inspection:point:query")
    @GetMapping("/{pointId}/qrcode")
    public AjaxResult getQrcode(@PathVariable Long pointId) {
        String qrcodeBase64 = inspectionPointService.getQrcodeBase64(pointId);
        // 确保Base64字符串放在data字段而不是msg字段
        return AjaxResult.success(qrcodeBase64);
    }

    /**
     * 下载单个点位二维码PNG图片
     *
     * @param pointId 点位ID
     * @param response HTTP响应
     */
    @SaCheckPermission("inspection:point:query")
    @GetMapping("/{pointId}/qrcode/download")
    public void downloadQrcode(@PathVariable Long pointId, HttpServletResponse response) {
        inspectionPointService.downloadQrcode(pointId, response);
    }

    /**
     * 批量生成二维码
     *
     * @param bo 批量生成请求
     * @return 任务信息
     */
    @SaCheckPermission("inspection:point:export")
    @PostMapping("/qrcode/batch")
    public AjaxResult batchGenerateQrcode(@Validated @RequestBody QrcodeBatchGenerateBo bo) {
        QrcodeBatchTaskVo task = inspectionPointService.batchGenerateQrcode(bo);
        return success(task);
    }

    /**
     * 查询批量生成进度
     *
     * @param taskId 任务ID
     * @return 任务状态
     */
    @SaCheckPermission("inspection:point:export")
    @GetMapping("/qrcode/batch/{taskId}")
    public AjaxResult getTaskStatus(@PathVariable String taskId) {
        QrcodeBatchTaskVo task = inspectionPointService.getTaskStatus(taskId);
        return success(task);
    }

}
