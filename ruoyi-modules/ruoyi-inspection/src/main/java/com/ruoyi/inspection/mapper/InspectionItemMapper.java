package com.ruoyi.inspection.mapper;

import com.mybatisflex.core.BaseMapper;
import com.ruoyi.inspection.domain.InspectionItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.Date;
import java.util.List;

/**
 * 巡查项目 Mapper接口
 *
 * @author James (Developer Agent)
 * @date 2025-11-12
 */
@Mapper
public interface InspectionItemMapper extends BaseMapper<InspectionItem> {

    /**
     * 查询巡检点的所有巡查项目（按顺序号排序）
     *
     * @param pointId 巡检点ID
     * @param tenantId 租户ID
     * @return 巡查项目列表
     */
    @Select("SELECT * FROM inspection_item WHERE point_id = #{pointId} AND tenant_id = #{tenantId} ORDER BY order_num ASC")
    List<InspectionItem> selectByPointId(@Param("pointId") Long pointId, @Param("tenantId") Long tenantId);

    /**
     * 查询巡检点的最大顺序号
     *
     * @param pointId 巡检点ID
     * @param tenantId 租户ID
     * @return 最大顺序号，如果没有记录返回0
     */
    @Select("SELECT COALESCE(MAX(order_num), 0) FROM inspection_item WHERE point_id = #{pointId} AND tenant_id = #{tenantId}")
    Integer selectMaxOrderNum(@Param("pointId") Long pointId, @Param("tenantId") Long tenantId);

    /**
     * 检查项目名称是否重复
     *
     * @param pointId 巡检点ID
     * @param itemName 项目名称
     * @param tenantId 租户ID
     * @param excludeItemId 排除的项目ID（编辑时使用，新增时传null）
     * @return 重复数量
     */
    @Select("<script>" +
            "SELECT COUNT(*) FROM inspection_item " +
            "WHERE point_id = #{pointId} " +
            "AND item_name = #{itemName} " +
            "AND tenant_id = #{tenantId} " +
            "<if test='excludeItemId != null'>" +
            "AND item_id != #{excludeItemId}" +
            "</if>" +
            "</script>")
    int countByName(@Param("pointId") Long pointId,
                    @Param("itemName") String itemName,
                    @Param("tenantId") Long tenantId,
                    @Param("excludeItemId") Long excludeItemId);

    /**
     * 检查顺序号是否重复
     *
     * @param pointId 巡检点ID
     * @param orderNum 顺序号
     * @param tenantId 租户ID
     * @param excludeItemId 排除的项目ID（编辑时使用，新增时传null）
     * @return 重复数量
     */
    @Select("<script>" +
            "SELECT COUNT(*) FROM inspection_item " +
            "WHERE point_id = #{pointId} " +
            "AND order_num = #{orderNum} " +
            "AND tenant_id = #{tenantId} " +
            "<if test='excludeItemId != null'>" +
            "AND item_id != #{excludeItemId}" +
            "</if>" +
            "</script>")
    int countByOrderNum(@Param("pointId") Long pointId,
                        @Param("orderNum") Integer orderNum,
                        @Param("tenantId") Long tenantId,
                        @Param("excludeItemId") Long excludeItemId);

    /**
     * 根据ID查询项目（带悲观锁）
     * 用于上移下移操作，防止并发冲突
     *
     * @param itemId 项目ID
     * @return 带锁的项目对象
     */
    @Select("SELECT * FROM inspection_item WHERE item_id = #{itemId} FOR UPDATE")
    InspectionItem selectByIdForUpdate(@Param("itemId") Long itemId);

    /**
     * 使用非常大的临时值作为中间过渡
     * 用于上移下移操作时避免唯一约束冲突
     */
    @Select("SELECT 999999 as temp_value")
    Integer getLargeTempValue();

    /**
     * 查询巡查项目的最大更新时间
     *
     * @return 最大更新时间
     */
    @Select("SELECT MAX(update_time) FROM inspection_item")
    Date selectMaxUpdateTime();

}
