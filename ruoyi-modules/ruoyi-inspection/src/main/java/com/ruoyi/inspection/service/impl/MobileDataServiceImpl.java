package com.ruoyi.inspection.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.inspection.domain.InspectionTask;
import com.ruoyi.inspection.domain.vo.DataVersionVo;
import com.ruoyi.inspection.domain.vo.InspectionTaskVo;
import com.ruoyi.inspection.domain.vo.InspectionTaskDetailVo;
import com.ruoyi.inspection.domain.bo.InspectionTaskBo;
import com.ruoyi.inspection.mapper.InspectionPointMapper;
import com.ruoyi.inspection.mapper.InspectionRouteMapper;
import com.ruoyi.inspection.mapper.InspectionItemMapper;
import com.ruoyi.inspection.mapper.InspectionTaskMapper;
import com.ruoyi.inspection.service.IMobileDataService;
import com.ruoyi.inspection.service.IInspectionTaskService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 移动端数据服务实现类
 *
 * @author James (Developer Agent)
 * @date 2025-11-25
 */
@Slf4j
@Service
public class MobileDataServiceImpl implements IMobileDataService {

    @Resource
    private InspectionRouteMapper inspectionRouteMapper;

    @Resource
    private InspectionPointMapper inspectionPointMapper;

    @Resource
    private InspectionItemMapper inspectionItemMapper;

    @Resource
    private InspectionTaskMapper inspectionTaskMapper;

    @Resource
    private IInspectionTaskService inspectionTaskService;

    /**
     * 获取数据版本信息
     * 返回各表的最后更新时间，用于移动端判断是否需要同步
     *
     * @return 数据版本信息
     */
    @Override
    public DataVersionVo getDataVersion() {
        Date routesVersion = inspectionRouteMapper.selectMaxUpdateTime();
        Date pointsVersion = inspectionPointMapper.selectMaxUpdateTime();
        Date itemsVersion = inspectionItemMapper.selectMaxUpdateTime();
        Date tasksVersion = inspectionTaskMapper.selectMaxUpdateTime();

        return DataVersionVo.builder()
            .routesVersion(routesVersion != null ? DateUtils.parseDateToStr(DateUtils.YYYY_MM_DD_HH_MM_SS, routesVersion) : null)
            .pointsVersion(pointsVersion != null ? DateUtils.parseDateToStr(DateUtils.YYYY_MM_DD_HH_MM_SS, pointsVersion) : null)
            .itemsVersion(itemsVersion != null ? DateUtils.parseDateToStr(DateUtils.YYYY_MM_DD_HH_MM_SS, itemsVersion) : null)
            .tasksVersion(tasksVersion != null ? DateUtils.parseDateToStr(DateUtils.YYYY_MM_DD_HH_MM_SS, tasksVersion) : null)
            .build();
    }

    /**
     * 获取巡检任务列表（移动端增强版）
     * 支持按日期和状态筛选，包含路线信息和点位进度
     *
     * @param bo 任务查询参数
     * @return 任务列表（包含路线信息、点位进度等）
     */
    @Override
    public List<InspectionTaskVo> getTaskList(InspectionTaskBo bo) {
        // 调用Mapper直接查询任务列表
        List<InspectionTaskVo> list = inspectionTaskMapper.selectTaskPage(bo);
        return list;
    }

    /**
     * 获取巡检任务详情（移动端）
     * 包含路线信息和点位列表
     *
     * @param taskId 任务ID
     * @return 任务详情
     */
    @Override
    public InspectionTaskVo getTaskDetail(Long taskId) {
        // 先检查任务是否存在
        if (ObjectUtil.isNull(taskId)) {
            throw new ServiceException("任务ID不能为空");
        }

        // 调用Service获取任务详情
        InspectionTaskDetailVo detail = inspectionTaskService.selectTaskDetailById(taskId);

        // 转换为移动端所需的VO
        if (ObjectUtil.isNull(detail)) {
            return null;
        }

        // 构建 InspectionTaskVo（仅映射共有字段）
        InspectionTaskVo vo = new InspectionTaskVo();
        vo.setTaskId(detail.getTaskId());
        vo.setDeptId(detail.getDeptId());
        vo.setDeptName(detail.getDeptName());
        vo.setRouteId(detail.getRouteId());
        vo.setRouteName(detail.getRouteName());
        vo.setRouteCode(detail.getRouteCode());
        vo.setCycleId(detail.getCycleId());
        vo.setCycleName(detail.getCycleName());
        vo.setCycleType(detail.getCycleType());
        vo.setPeriodId(detail.getPeriodId());
        vo.setPeriodName(detail.getPeriodName());
        vo.setTaskDate(detail.getTaskDate());
        vo.setStatus(detail.getStatus());
        vo.setVersion(detail.getVersion());
        vo.setCreateTime(detail.getCreateTime());
        vo.setCreateBy(detail.getCreateBy());
        vo.setCreateByName(detail.getCreateByName());
        // 设置点位数量
        if (detail.getPoints() != null) {
            vo.setPointCount(detail.getPoints().size());
        }

        return vo;
    }

    // 注意：以下任务操作方法已从此Service移除，相关功能已迁移至 MobileTaskController
    // 任务操作功能(开始、继续、退出、统计)现在直接使用 IInspectionTaskService
}
