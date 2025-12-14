package com.ruoyi.inspection.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import cn.hutool.core.util.StrUtil;
import com.ruoyi.common.core.core.domain.R;
import com.ruoyi.common.web.core.BaseController;
import com.ruoyi.inspection.domain.bo.InspectionPointBo;
import com.ruoyi.inspection.domain.bo.InspectionRouteBo;
import com.ruoyi.inspection.domain.bo.InspectionTaskBo;
import com.ruoyi.inspection.domain.vo.DataVersionVo;
import com.ruoyi.inspection.domain.vo.InspectionItemVo;
import com.ruoyi.inspection.domain.vo.InspectionPointVo;
import com.ruoyi.inspection.domain.vo.InspectionRouteVo;
import com.ruoyi.inspection.domain.vo.InspectionTaskVo;
import com.ruoyi.inspection.service.IInspectionItemService;
import com.ruoyi.inspection.service.IInspectionPointService;
import com.ruoyi.inspection.service.IInspectionRouteService;
import com.ruoyi.inspection.service.IMobileDataService;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 移动端数据接口Controller
 *
 * @author James (Developer Agent)
 * @date 2025-11-25
 */
@Slf4j
@Validated
@RequiredArgsConstructor
@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/mobile")
public class MobileDataController extends BaseController {

    @Resource
    private IMobileDataService mobileDataService;

    @Resource
    private IInspectionRouteService inspectionRouteService;

    @Resource
    private IInspectionPointService inspectionPointService;

    @Resource
    private IInspectionItemService inspectionItemService;

    /**
     * 获取数据版本信息
     * 用于移动端判断是否需要同步数据
     *
     * @return 各表最后更新时间
     */
    @SaIgnore
    @GetMapping("/data-version")
    public R<DataVersionVo> getDataVersion() {
        DataVersionVo version = mobileDataService.getDataVersion();
        return R.ok(version);
    }

    /**
     * 获取巡检路线列表（移动端）
     * 仅返回已启用的路线及其关联点位
     *
     * @return 路线列表
     */
    @SaIgnore
    @GetMapping("/routes")
    public R<List<InspectionRouteVo>> getRoutes() {
        InspectionRouteBo bo = new InspectionRouteBo();
        bo.setIsEnabled(1); // 只获取已启用的路线
        return R.ok(inspectionRouteService.selectRoutePage(bo).getRows());
    }

    /**
     * 获取巡检点位列表（移动端）
     * 仅返回已启用的点位
     *
     * @return 点位列表
     */
    @SaIgnore
    @GetMapping("/points")
    public R<List<InspectionPointVo>> getPoints() {
        InspectionPointBo bo = new InspectionPointBo();
        List<InspectionPointVo> points = inspectionPointService.selectPointList(bo);
        return R.ok(points);
    }

    /**
     * 获取巡查项目列表（移动端）
     * 返回所有巡查项目配置
     *
     * @return 巡查项目列表
     */
    @SaIgnore
    @GetMapping("/inspection-items")
    public R<List<InspectionItemVo>> getInspectionItems() {
        // 返回空列表，移动端应该通过点位ID查询项目
        return R.ok(Collections.emptyList());
    }

    /**
     * 获取巡检任务列表（移动端）
     * 支持按日期和状态筛选，默认返回未开始和进行中的任务
     *
     * @param date    任务日期（可选，格式：YYYY-MM-DD）
     * @param status  任务状态（可选：NOT_STARTED, IN_PROGRESS, COMPLETED）
     * @return 任务列表（包含路线信息和点位进度）
     */
    @SaIgnore
    @GetMapping("/tasks")
    public R<List<InspectionTaskVo>> getTasks(
            @RequestParam(required = false) String date,
            @RequestParam(required = false) String status) {
        InspectionTaskBo bo = new InspectionTaskBo();

        // 设置日期筛选
        if (StrUtil.isNotBlank(date)) {
            LocalDate taskDate = LocalDate.parse(date, DateTimeFormatter.ISO_LOCAL_DATE);
            bo.setStartDate(taskDate);
            bo.setEndDate(taskDate);
        }

        // 如果指定状态，添加到状态列表中
        if (StrUtil.isNotBlank(status)) {
            bo.setStatuses(Collections.singletonList(status));
        }

        // 使用移动端增强的查询方法（包含路线信息和点位进度）
        List<InspectionTaskVo> tasks = mobileDataService.getTaskList(bo);
        return R.ok(tasks);
    }

    /**
     * 获取巡检任务详情（移动端）
     * 包含路线信息和点位列表
     *
     * @param taskId 任务ID
     * @return 任务详情
     */
    @SaIgnore
    @GetMapping("/tasks/{taskId}")
    public R<InspectionTaskVo> getTaskDetail(@PathVariable Long taskId) {
        InspectionTaskVo task = mobileDataService.getTaskDetail(taskId);
        return R.ok(task);
    }

    /**
     * 获取指定点位的巡查项目列表（移动端）
     * 用于填写巡查项目时获取该点位需要填写的项目配置
     *
     * @param pointId 点位ID
     * @return 巡查项目列表（按顺序号排序）
     */
    @SaIgnore
    @GetMapping("/inspection-items/{pointId}")
    public R<List<InspectionItemVo>> getInspectionItemsByPoint(@PathVariable Long pointId) {
        List<InspectionItemVo> items = inspectionItemService.listByPointId(pointId);
        return R.ok(items);
    }

    // 注意：以下任务操作功能已迁移至 MobileTaskController (admin模块)
    // - POST /mobile/tasks/{taskId}/start - 开始巡检
    // - GET /mobile/tasks/{taskId}/continue - 继续巡检
    // - POST /mobile/tasks/{taskId}/exit - 退出巡检
    // - GET /mobile/tasks/statistics - 任务统计

    // 注意：巡检记录上传功能已迁移至 MobileRecordController (admin模块)
    // - POST /mobile/inspection-records/upload - 上传巡检记录
}
