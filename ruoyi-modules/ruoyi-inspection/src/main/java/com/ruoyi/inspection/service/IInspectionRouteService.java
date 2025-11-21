package com.ruoyi.inspection.service;

import com.ruoyi.common.orm.core.page.TableDataInfo;
import com.ruoyi.common.orm.core.service.IBaseService;
import com.ruoyi.inspection.domain.InspectionRoute;
import com.ruoyi.inspection.domain.bo.InspectionRouteBo;
import com.ruoyi.inspection.domain.bo.RoutePointBo;
import com.ruoyi.inspection.domain.vo.InspectionRouteVo;

import java.util.List;

/**
 * 巡检路线Service接口
 *
 * @author James (Developer Agent)
 * @date 2025-11-18
 */
public interface IInspectionRouteService extends IBaseService<InspectionRoute> {

    /**
     * 分页查询路线列表
     *
     * @param bo 查询参数
     * @return 路线分页列表
     */
    TableDataInfo<InspectionRouteVo> selectRoutePage(InspectionRouteBo bo);

    /**
     * 查询路线详情（含点位列表）
     *
     * @param routeId 路线ID
     * @return 路线详情
     */
    InspectionRouteVo selectRouteById(Long routeId);

    /**
     * 新增路线
     *
     * @param bo 路线信息
     * @return 是否成功
     */
    boolean insertRoute(InspectionRouteBo bo);

    /**
     * 更新路线
     *
     * @param bo 路线信息
     * @return 是否成功
     */
    boolean updateRoute(InspectionRouteBo bo);

    /**
     * 删除路线（软删除，检查引用）
     *
     * @param routeIds 路线ID数组
     * @return 是否成功
     */
    boolean deleteRouteByIds(Long[] routeIds);

    /**
     * 锁定路线
     *
     * @param routeId 路线ID
     */
    void lockRoute(Long routeId);

    /**
     * 解锁路线
     *
     * @param routeId 路线ID
     */
    void unlockRoute(Long routeId);

    /**
     * 添加点位到路线
     *
     * @param routeId 路线ID
     * @param points 点位列表
     * @return 是否成功
     */
    boolean addPointsToRoute(Long routeId, List<RoutePointBo> points);

    /**
     * 从路线移除点位
     *
     * @param routeId 路线ID
     * @param pointId 点位ID
     * @return 是否成功
     */
    boolean removePointFromRoute(Long routeId, Long pointId);

    /**
     * 点位上移
     *
     * @param routePointId 路线点位关联ID
     * @return 是否成功
     */
    boolean movePointUp(Long routePointId);

    /**
     * 点位下移
     *
     * @param routePointId 路线点位关联ID
     * @return 是否成功
     */
    boolean movePointDown(Long routePointId);

    /**
     * 批量更新点位顺序（拖拽后调用）
     *
     * @param routeId 路线ID
     * @param points 点位列表
     * @return 是否成功
     */
    boolean updatePointsOrder(Long routeId, List<RoutePointBo> points);
}
