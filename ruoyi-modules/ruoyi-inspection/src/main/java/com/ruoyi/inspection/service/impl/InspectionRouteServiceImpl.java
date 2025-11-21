package com.ruoyi.inspection.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.MapstructUtils;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.orm.core.page.PageQuery;
import com.ruoyi.common.security.utils.LoginHelper;
import com.ruoyi.common.orm.core.page.TableDataInfo;
import com.ruoyi.common.orm.core.service.impl.BaseServiceImpl;
import com.ruoyi.inspection.domain.InspectionCycle;
import com.ruoyi.inspection.domain.InspectionRoute;
import com.ruoyi.inspection.domain.InspectionRoutePoint;
import com.ruoyi.inspection.domain.InspectionTimePeriod;
import com.ruoyi.inspection.domain.bo.InspectionRouteBo;
import com.ruoyi.inspection.domain.bo.RoutePointBo;
import com.ruoyi.inspection.domain.vo.InspectionRouteVo;
import com.ruoyi.inspection.domain.vo.RoutePointVo;
import com.ruoyi.inspection.mapper.InspectionCycleMapper;
import com.ruoyi.inspection.mapper.InspectionRouteMapper;
import com.ruoyi.inspection.mapper.InspectionRoutePointMapper;
import com.ruoyi.inspection.mapper.InspectionTimePeriodMapper;
import com.ruoyi.inspection.service.IInspectionRouteService;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 巡检路线Service实现类
 *
 * @author James (Developer Agent)
 * @date 2025-11-18
 */
@RequiredArgsConstructor
@Service
public class InspectionRouteServiceImpl extends BaseServiceImpl<InspectionRouteMapper, InspectionRoute> implements IInspectionRouteService {

    @Resource
    private InspectionRouteMapper routeMapper;

    @Resource
    private InspectionRoutePointMapper routePointMapper;

    @Resource
    private InspectionCycleMapper cycleMapper;

    @Resource
    private InspectionTimePeriodMapper periodMapper;

    @Override
    public QueryWrapper query() {
        return super.query();
    }

    /**
     * 根据查询条件构建QueryWrapper
     */
    private QueryWrapper buildQueryWrapper(InspectionRouteBo bo) {
        QueryWrapper queryWrapper = super.buildBaseQueryWrapper();

        // 只查询未删除的记录
        queryWrapper.eq("is_deleted", 0);

        // 路线名称模糊搜索
        if (StrUtil.isNotBlank(bo.getRouteName())) {
            queryWrapper.like("route_name", bo.getRouteName());
        }

        // 路线编号精确搜索
        if (StrUtil.isNotBlank(bo.getRouteCode())) {
            queryWrapper.eq("route_code", bo.getRouteCode());
        }

        // 所属部门筛选
        if (ObjectUtil.isNotNull(bo.getDeptId())) {
            queryWrapper.eq("dept_id", bo.getDeptId());
        }

        // 路线类别筛选
        if (StrUtil.isNotBlank(bo.getRouteCategory())) {
            queryWrapper.eq("route_category", bo.getRouteCategory());
        }

        // 是否启用筛选
        if (ObjectUtil.isNotNull(bo.getIsEnabled())) {
            queryWrapper.eq("is_enabled", bo.getIsEnabled());
        }

        // 排序
        queryWrapper.orderBy("create_time", false);

        return queryWrapper;
    }

    @Override
    public TableDataInfo<InspectionRouteVo> selectRoutePage(InspectionRouteBo bo) {
        // 构建查询条件
        QueryWrapper queryWrapper = buildQueryWrapper(bo);
        // 使用pageAs方法进行分页查询
        Page<InspectionRouteVo> page = this.pageAs(PageQuery.build(), queryWrapper, InspectionRouteVo.class);

        // 填充关联字段
        List<InspectionRouteVo> records = page.getRecords();
        if (!records.isEmpty()) {
            fillRelatedFields(records);
        }

        return TableDataInfo.build(page);
    }

    /**
     * 填充关联字段（部门名称、路线类别标签、周期名称、时段名称、点位列表）
     */
    private void fillRelatedFields(List<InspectionRouteVo> records) {
        // 路线类别映射
        java.util.Map<String, String> categoryMap = new java.util.HashMap<>();
        categoryMap.put("daily", "日常巡检");
        categoryMap.put("special", "专项巡检");
        categoryMap.put("emergency", "应急巡检");

        // 填充字段
        for (InspectionRouteVo vo : records) {
            // 部门名称（直接查询sys_dept表）
            if (vo.getDeptId() != null) {
                String deptName = routeMapper.selectDeptNameById(vo.getDeptId());
                vo.setDeptName(deptName);
            }

            // 路线类别标签
            if (vo.getRouteCategory() != null) {
                vo.setRouteCategoryLabel(categoryMap.getOrDefault(vo.getRouteCategory(), vo.getRouteCategory()));
            }

            // 周期名称
            if (vo.getCycleId() != null) {
                InspectionCycle cycle = cycleMapper.selectOneById(vo.getCycleId());
                if (cycle != null) {
                    vo.setCycleName(cycle.getCycleName());
                }
            }
            // 时段名称
            if (vo.getPeriodId() != null) {
                InspectionTimePeriod period = periodMapper.selectOneById(vo.getPeriodId());
                if (period != null) {
                    vo.setPeriodName(period.getPeriodName());
                }
            }
            // 点位列表（用于显示点位数量）
            List<RoutePointVo> points = routePointMapper.selectPointsByRouteId(vo.getRouteId());
            vo.setPoints(points);
        }
    }

    @Override
    public InspectionRouteVo selectRouteById(Long routeId) {
        // 查询路线基本信息
        InspectionRoute route = this.getById(routeId);
        if (route == null) {
            throw new ServiceException("路线不存在");
        }

        // 转换为VO
        InspectionRouteVo vo = MapstructUtils.convert(route, InspectionRouteVo.class);

        // 路线类别映射
        java.util.Map<String, String> categoryMap = new java.util.HashMap<>();
        categoryMap.put("daily", "日常巡检");
        categoryMap.put("special", "专项巡检");
        categoryMap.put("emergency", "应急巡检");

        // 填充部门名称
        if (vo.getDeptId() != null) {
            String deptName = routeMapper.selectDeptNameById(vo.getDeptId());
            vo.setDeptName(deptName);
        }

        // 填充路线类别标签
        if (vo.getRouteCategory() != null) {
            vo.setRouteCategoryLabel(categoryMap.getOrDefault(vo.getRouteCategory(), vo.getRouteCategory()));
        }

        // 填充周期名称
        if (vo.getCycleId() != null) {
            InspectionCycle cycle = cycleMapper.selectOneById(vo.getCycleId());
            if (cycle != null) {
                vo.setCycleName(cycle.getCycleName());
            }
        }

        // 填充时段名称
        if (vo.getPeriodId() != null) {
            InspectionTimePeriod period = periodMapper.selectOneById(vo.getPeriodId());
            if (period != null) {
                vo.setPeriodName(period.getPeriodName());
            }
        }

        // 查询关联点位列表
        List<RoutePointVo> points = routePointMapper.selectPointsByRouteId(routeId);
        vo.setPoints(points);

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertRoute(InspectionRouteBo bo) {
        // 检查路线名称唯一性
        QueryWrapper nameQuery = QueryWrapper.create()
            .eq("route_name", bo.getRouteName())
            .eq("is_deleted", 0);
        long count = this.count(nameQuery);
        if (count > 0) {
            throw new ServiceException("同一租户下已存在相同名称的路线");
        }

        // 检查路线编号唯一性
        QueryWrapper codeQuery = QueryWrapper.create()
            .eq("route_code", bo.getRouteCode())
            .eq("is_deleted", 0);
        count = this.count(codeQuery);
        if (count > 0) {
            throw new ServiceException("同一租户下已存在相同编号的路线");
        }

        // 转换为实体
        InspectionRoute route = MapstructUtils.convert(bo, InspectionRoute.class);
        route.setIsDeleted(0);
        route.setLockCount(0);

        // 保存路线
        this.save(route);

        // 保存点位列表
        if (bo.getPoints() != null && !bo.getPoints().isEmpty()) {
            addPointsToRoute(route.getRouteId(), bo.getPoints());
        }

        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateRoute(InspectionRouteBo bo) {
        if (bo.getRouteId() == null) {
            throw new ServiceException("路线ID不能为空");
        }

        // 查询原路线信息
        InspectionRoute oldRoute = this.getById(bo.getRouteId());
        if (oldRoute == null || oldRoute.getIsDeleted() == 1) {
            throw new ServiceException("路线不存在或已删除");
        }

        // 检查锁定状态
        if (oldRoute.getLockCount() > 0) {
            // 锁定状态下禁止修改关键字段
            if (bo.getCycleId() != null && !bo.getCycleId().equals(oldRoute.getCycleId())) {
                throw new ServiceException("该路线正在被任务使用，关联周期不可修改");
            }
            if (bo.getPeriodId() != null && !bo.getPeriodId().equals(oldRoute.getPeriodId())) {
                throw new ServiceException("该路线正在被任务使用，关联时段不可修改");
            }
            // 保持cycleId和periodId不变
            bo.setCycleId(oldRoute.getCycleId());
            bo.setPeriodId(oldRoute.getPeriodId());
        }

        // 检查路线名称唯一性（排除自己）
        if (StrUtil.isNotBlank(bo.getRouteName())) {
            QueryWrapper nameQuery = QueryWrapper.create()
                .eq("route_name", bo.getRouteName())
                .ne("route_id", bo.getRouteId())
                .eq("is_deleted", 0);
            long count = this.count(nameQuery);
            if (count > 0) {
                throw new ServiceException("同一租户下已存在相同名称的路线");
            }
        }

        // 检查路线编号唯一性（排除自己）
        if (StrUtil.isNotBlank(bo.getRouteCode())) {
            QueryWrapper codeQuery = QueryWrapper.create()
                .eq("route_code", bo.getRouteCode())
                .ne("route_id", bo.getRouteId())
                .eq("is_deleted", 0);
            long count = this.count(codeQuery);
            if (count > 0) {
                throw new ServiceException("同一租户下已存在相同编号的路线");
            }
        }

        // 转换为实体
        InspectionRoute route = MapstructUtils.convert(bo, InspectionRoute.class);
        route.setIsDeleted(oldRoute.getIsDeleted());
        route.setLockCount(oldRoute.getLockCount());
        route.setVersion(oldRoute.getVersion());

        // 更新路线
        return this.updateById(route);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteRouteByIds(Long[] routeIds) {
        for (Long routeId : routeIds) {
            // TODO: 检查是否被任务引用（inspection_task表创建后启用）
            // int taskCount = routeMapper.countReferencedTasks(routeId);
            // if (taskCount > 0) {
            //     throw new ServiceException("路线已被" + taskCount + "个任务引用，无法删除");
            // }

            // 执行软删除
            InspectionRoute route = this.getById(routeId);
            if (route != null && route.getIsDeleted() == 0) {
                route.setIsDeleted(1);
                route.setDeleteTime(new Date());
                this.updateById(route);
            }
        }
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void lockRoute(Long routeId) {
        InspectionRoute route = this.getById(routeId);
        if (route == null || route.getIsDeleted() == 1) {
            throw new ServiceException("路线不存在");
        }

        int rows = routeMapper.lockRoute(routeId, route.getVersion());
        if (rows == 0) {
            throw new ServiceException("路线已被其他用户修改，请刷新后重试");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unlockRoute(Long routeId) {
        InspectionRoute route = this.getById(routeId);
        if (route == null || route.getIsDeleted() == 1) {
            throw new ServiceException("路线不存在");
        }

        int rows = routeMapper.unlockRoute(routeId, route.getVersion());
        if (rows == 0) {
            throw new ServiceException("路线已被其他用户修改，请刷新后重试");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addPointsToRoute(Long routeId, List<RoutePointBo> points) {
        if (points == null || points.isEmpty()) {
            return false;
        }

        // 查询当前最大序号
        QueryWrapper query = QueryWrapper.create()
            .eq("route_id", routeId)
            .eq("deleted", 0)
            .orderBy("order_num", false)
            .limit(1);

        List<InspectionRoutePoint> existingPoints = routePointMapper.selectListByQuery(query);
        int maxOrder = existingPoints.isEmpty() ? 0 : existingPoints.get(0).getOrderNum();

        // 批量插入
        List<InspectionRoutePoint> routePoints = new ArrayList<>();
        Long tenantId = LoginHelper.getTenantId();
        Long userId = LoginHelper.getUserId();
        Date now = new Date();

        for (int i = 0; i < points.size(); i++) {
            RoutePointBo pointBo = points.get(i);
            InspectionRoutePoint rp = MapstructUtils.convert(pointBo, InspectionRoutePoint.class);
            rp.setRouteId(routeId);
            rp.setOrderNum(maxOrder + i + 1);
            rp.setDeleted(0);
            rp.setTenantId(tenantId);
            rp.setCreateTime(now);
            rp.setUpdateTime(now);
            rp.setCreateBy(userId);
            rp.setUpdateBy(userId);
            routePoints.add(rp);
        }

        return routePointMapper.batchInsertRoutePoints(routePoints) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removePointFromRoute(Long routeId, Long pointId) {
        // 查找路线点位关联记录
        QueryWrapper query = QueryWrapper.create()
            .eq("route_id", routeId)
            .eq("point_id", pointId)
            .eq("deleted", 0);

        InspectionRoutePoint routePoint = routePointMapper.selectOneByQuery(query);
        if (routePoint == null) {
            throw new ServiceException("路线点位关联不存在");
        }

        // 执行逻辑删除
        routePoint.setDeleted(1);
        return routePointMapper.update(routePoint) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean movePointUp(Long routePointId) {
        // 悲观锁查询当前点位
        InspectionRoutePoint current = routePointMapper.selectByIdForUpdate(routePointId);
        if (current == null) {
            throw new ServiceException("路线点位不存在");
        }

        // 查询上一个点位
        QueryWrapper query = QueryWrapper.create()
            .eq("route_id", current.getRouteId())
            .and("order_num < ?", current.getOrderNum())
            .eq("deleted", 0)
            .orderBy("order_num", false)
            .limit(1);

        InspectionRoutePoint previous = routePointMapper.selectOneByQuery(query);
        if (previous == null) {
            throw new ServiceException("已经是第一个点位，无法上移");
        }

        // 交换order_num
        int tempOrder = current.getOrderNum();
        current.setOrderNum(previous.getOrderNum());
        previous.setOrderNum(tempOrder);

        routePointMapper.update(current);
        routePointMapper.update(previous);

        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean movePointDown(Long routePointId) {
        // 悲观锁查询当前点位
        InspectionRoutePoint current = routePointMapper.selectByIdForUpdate(routePointId);
        if (current == null) {
            throw new ServiceException("路线点位不存在");
        }

        // 查询下一个点位
        QueryWrapper query = QueryWrapper.create()
            .eq("route_id", current.getRouteId())
            .and("order_num > ?", current.getOrderNum())
            .eq("deleted", 0)
            .orderBy("order_num", true)
            .limit(1);

        InspectionRoutePoint next = routePointMapper.selectOneByQuery(query);
        if (next == null) {
            throw new ServiceException("已经是最后一个点位，无法下移");
        }

        // 交换order_num
        int tempOrder = current.getOrderNum();
        current.setOrderNum(next.getOrderNum());
        next.setOrderNum(tempOrder);

        routePointMapper.update(current);
        routePointMapper.update(next);

        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updatePointsOrder(Long routeId, List<RoutePointBo> points) {
        if (points == null || points.isEmpty()) {
            return false;
        }

        List<InspectionRoutePoint> routePoints = new ArrayList<>();
        for (int i = 0; i < points.size(); i++) {
            RoutePointBo pointBo = points.get(i);
            InspectionRoutePoint rp = MapstructUtils.convert(pointBo, InspectionRoutePoint.class);
            rp.setRouteId(routeId);
            rp.setOrderNum(i + 1);
            routePoints.add(rp);
        }

        int successCount = 0;
        for (InspectionRoutePoint rp : routePoints) {
            // 使用乐观锁更新
            QueryWrapper query = QueryWrapper.create()
                .where("route_point_id = {0}", rp.getRoutePointId());

            int rows = routePointMapper.updateByQuery(rp, query);
            if (rows > 0) {
                successCount++;
            }
        }

        return successCount > 0;
    }
}
