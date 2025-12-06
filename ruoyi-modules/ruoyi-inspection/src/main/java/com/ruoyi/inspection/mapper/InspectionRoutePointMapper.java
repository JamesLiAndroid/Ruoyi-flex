package com.ruoyi.inspection.mapper;

import com.mybatisflex.core.BaseMapper;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

import com.ruoyi.inspection.domain.InspectionRoutePoint;
import com.ruoyi.inspection.domain.vo.RoutePointVo;

/**
 * 路线点位Mapper接口
 *
 * @author James (Developer Agent)
 * @date 2025-11-18
 */
@Mapper
public interface InspectionRoutePointMapper extends BaseMapper<InspectionRoutePoint> {

    /**
     * 查询路线的点位列表（按order_num排序）
     *
     * @param routeId 路线ID
     * @return 点位列表
     */
    @Select("""
        SELECT 
            rp.route_point_id,
            rp.point_id,
            p.point_code,
            p.point_name,
            p.location,
            rp.order_num,
            rp.is_photo_required
        FROM inspection_route_point rp
        JOIN inspection_point p ON rp.point_id = p.point_id
        WHERE rp.route_id = #{routeId} AND rp.deleted = 0 AND p.del_flag = 0
        ORDER BY rp.order_num ASC
        """)
    List<RoutePointVo> selectPointsByRouteId(@Param("routeId") Long routeId);

    /**
     * 悲观锁查询（用于上移下移）
     *
     * @param id 路线点位关联ID
     * @return 路线点位信息
     */
    @Select("SELECT * FROM inspection_route_point WHERE route_point_id = #{id} FOR UPDATE")
    InspectionRoutePoint selectByIdForUpdate(@Param("id") Long id);

    /**
     * 批量插入点位
     *
     * @param points 点位列表
     * @return 插入行数
     */
    @Insert("""
        <script>
        INSERT INTO inspection_route_point (
            route_id, point_id, order_num, is_photo_required, tenant_id, version, deleted, create_time, update_time, create_by, update_by
        ) VALUES
        <foreach collection="points" item="point" separator=",">
            (#{point.routeId}, #{point.pointId}, #{point.orderNum}, #{point.isPhotoRequired}, #{point.tenantId}, 1, 0, #{point.createTime}, #{point.updateTime}, #{point.createBy}, #{point.updateBy})
        </foreach>
        </script>
        """)
    int batchInsertRoutePoints(@Param("points") List<InspectionRoutePoint> points);

    /**
     * 查询路线下未删除的点位数量
     *
     * @param routeId 路线ID
     * @return 点位数量
     */
    @Select("SELECT COUNT(*) FROM inspection_route_point WHERE route_id = #{routeId} AND deleted = 0")
    int countPointsByRouteId(@Param("routeId") Long routeId);

    /**
     * 查询路线点位是否需要强制拍照
     *
     * @param routeId 路线ID
     * @param pointId 点位ID
     * @return 是否强制拍照（true=是，false=否，null=未配置）
     */
    @Select("SELECT is_photo_required FROM inspection_route_point WHERE route_id = #{routeId} AND point_id = #{pointId} AND deleted = 0")
    Boolean selectIsPhotoRequired(@Param("routeId") Long routeId, @Param("pointId") Long pointId);
}
