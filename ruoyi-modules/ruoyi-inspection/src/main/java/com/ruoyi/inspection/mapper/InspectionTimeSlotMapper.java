package com.ruoyi.inspection.mapper;

import com.mybatisflex.core.BaseMapper;
import com.ruoyi.inspection.domain.InspectionTimeSlot;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 时段信息Mapper接口
 *
 * 提供时段信息相关的数据库操作，包括：
 * - 基础CRUD操作（继承BaseMapper）
 * - 自定义查询方法（多租户支持）
 * - 业务相关查询（顺序号、跨天判断等）
 *
 * @author James (Developer Agent)
 * @date 2025-11-13
 */
@Mapper
public interface InspectionTimeSlotMapper extends BaseMapper<InspectionTimeSlot> {

    /**
     * 查询时段定义的所有时段信息（按顺序号排序）
     * 支持多租户隔离，自动添加tenant_id过滤
     *
     * @param periodId 时段定义ID
     * @param tenantId 租户ID
     * @return 时段信息列表
     */
    @Select("SELECT * FROM inspection_time_slot " +
            "WHERE period_id = #{periodId} " +
            "AND tenant_id = #{tenantId} " +
            "AND deleted = 0 " +
            "ORDER BY order_num ASC")
    List<InspectionTimeSlot> selectByPeriodId(@Param("periodId") Long periodId, @Param("tenantId") Long tenantId);

    /**
     * 查询时段定义的所有时段信息（包含跨天标识）
     * 返回包含is_cross_day字段的完整数据
     *
     * @param periodId 时段定义ID
     * @param tenantId 租户ID
     * @return 时段信息列表
     */
    @Select("SELECT slot_id, period_id, start_time, end_time, order_num, is_cross_day, version, " +
            "create_time, update_time " +
            "FROM inspection_time_slot " +
            "WHERE period_id = #{periodId} " +
            "AND tenant_id = #{tenantId} " +
            "AND deleted = 0 " +
            "ORDER BY order_num ASC")
    List<InspectionTimeSlot> selectDetailByPeriodId(@Param("periodId") Long periodId, @Param("tenantId") Long tenantId);

    /**
     * 查询最大顺序号
     * 用于新增时段信息时自动生成顺序号
     *
     * @param periodId 时段定义ID
     * @param tenantId 租户ID
     * @return 最大顺序号（如果没有则为0）
     */
    @Select("SELECT COALESCE(MAX(order_num), 0) FROM inspection_time_slot " +
            "WHERE period_id = #{periodId} " +
            "AND tenant_id = #{tenantId} " +
            "AND deleted = 0")
    Integer selectMaxOrderNum(@Param("periodId") Long periodId, @Param("tenantId") Long tenantId);

    /**
     * 根据ID查询时段信息（带悲观锁）
     * 用于上移下移等并发操作
     *
     * @param slotId 时段信息ID
     * @return 时段信息对象
     */
    @Select("SELECT * FROM inspection_time_slot " +
            "WHERE slot_id = #{slotId} " +
            "FOR UPDATE")
    InspectionTimeSlot selectByIdForUpdate(@Param("slotId") Long slotId);

    /**
     * 查询指定顺序号的时段信息
     * 用于顺序号唯一性校验
     *
     * @param periodId 时段定义ID
     * @param orderNum 顺序号
     * @param tenantId 租户ID
     * @param excludeSlotId 排除的时段信息ID（修改时排除自身）
     * @return 匹配的时段信息数量
     */
    @Select("SELECT COUNT(*) FROM inspection_time_slot " +
            "WHERE period_id = #{periodId} " +
            "AND order_num = #{orderNum} " +
            "AND tenant_id = #{tenantId} " +
            "AND deleted = 0 " +
            "AND slot_id != #{excludeSlotId}")
    int countByOrderNum(@Param("periodId") Long periodId,
                       @Param("orderNum") Integer orderNum,
                       @Param("tenantId") Long tenantId,
                       @Param("excludeSlotId") Long excludeSlotId);

    /**
     * 检查顺序号是否存在（新增时使用）
     *
     * @param periodId 时段定义ID
     * @param orderNum 顺序号
     * @param tenantId 租户ID
     * @return 是否存在相同顺序号
     */
    default boolean existsByOrderNum(Long periodId, Integer orderNum, Long tenantId) {
        return countByOrderNum(periodId, orderNum, tenantId, -1L) > 0;
    }

    /**
     * 查询相邻的时段信息（用于上移下移）
     * 获取指定顺序号的相邻时段信息
     *
     * @param periodId 时段定义ID
     * @param orderNum 当前顺序号
     * @param direction 方向："prev"=上一个，"next"=下一个
     * @param tenantId 租户ID
     * @return 相邻的时段信息
     */
    @Select("<script>" +
            "SELECT * FROM inspection_time_slot " +
            "WHERE period_id = #{periodId} " +
            "AND tenant_id = #{tenantId} " +
            "AND deleted = 0 " +
            "<choose>" +
            "  <when test='direction == \"prev\"'>" +
            "    AND order_num &lt; #{orderNum} " +
            "    ORDER BY order_num DESC " +
            "    LIMIT 1" +
            "  </when>" +
            "  <when test='direction == \"next\"'>" +
            "    AND order_num &gt; #{orderNum} " +
            "    ORDER BY order_num ASC " +
            "    LIMIT 1" +
            "  </when>" +
            "</choose>" +
            "</script>")
    InspectionTimeSlot selectAdjacentSlot(@Param("periodId") Long periodId,
                                         @Param("orderNum") Integer orderNum,
                                         @Param("direction") String direction,
                                         @Param("tenantId") Long tenantId);

    /**
     * 查询跨天时段数量
     * 统计指定时段定义下的跨天时段数量
     *
     * @param periodId 时段定义ID
     * @param tenantId 租户ID
     * @return 跨天时段数量
     */
    @Select("SELECT COUNT(*) FROM inspection_time_slot " +
            "WHERE period_id = #{periodId} " +
            "AND tenant_id = #{tenantId} " +
            "AND deleted = 0 " +
            "AND is_cross_day = 1")
    int countCrossDaySlots(@Param("periodId") Long periodId, @Param("tenantId") Long tenantId);

    /**
     * 查询非跨天时段数量
     * 统计指定时段定义下的非跨天时段数量
     *
     * @param periodId 时段定义ID
     * @param tenantId 租户ID
     * @return 非跨天时段数量
     */
    @Select("SELECT COUNT(*) FROM inspection_time_slot " +
            "WHERE period_id = #{periodId} " +
            "AND tenant_id = #{tenantId} " +
            "AND deleted = 0 " +
            "AND is_cross_day = 0")
    int countNonCrossDaySlots(@Param("periodId") Long periodId, @Param("tenantId") Long tenantId);

    /**
     * 批量插入时段信息
     * 用于批量生成功能
     *
     * @param slots 时段信息列表
     * @return 影响的行数
     */
    default int batchInsert(List<InspectionTimeSlot> slots) {
        if (slots == null || slots.isEmpty()) {
            return 0;
        }
        return insertBatch(slots, slots.size());
    }

    /**
     * 批量删除时段信息（逻辑删除）
     * 更新deleted字段为1
     *
     * @param slotIds 时段信息ID列表
     * @param tenantId 租户ID
     * @return 影响的行数
     */
    @Update("<script>" +
            "UPDATE inspection_time_slot " +
            "SET deleted = 1, update_time = CURRENT_TIMESTAMP " +
            "WHERE slot_id IN " +
            "<foreach collection='slotIds' item='id' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach> " +
            "AND tenant_id = #{tenantId}" +
            "</script>")
    int batchDeleteByIds(@Param("slotIds") List<Long> slotIds, @Param("tenantId") Long tenantId);

    /**
     * 删除指定时段定义下的所有时段信息
     * 用于级联删除
     *
     * @param periodId 时段定义ID
     * @param tenantId 租户ID
     * @return 影响的行数
     */
    @Update("UPDATE inspection_time_slot " +
            "SET deleted = 1, update_time = CURRENT_TIMESTAMP " +
            "WHERE period_id = #{periodId} " +
            "AND tenant_id = #{tenantId}")
    int deleteByPeriodId(@Param("periodId") Long periodId, @Param("tenantId") Long tenantId);

    /**
     * 统计时段信息数量（按时段定义）
     *
     * @param periodId 时段定义ID
     * @param tenantId 租户ID
     * @return 时段信息数量
     */
    @Select("SELECT COUNT(*) FROM inspection_time_slot " +
            "WHERE period_id = #{periodId} " +
            "AND tenant_id = #{tenantId} " +
            "AND deleted = 0")
    long countByPeriodId(@Param("periodId") Long periodId, @Param("tenantId") Long tenantId);

    /**
     * 查询指定时间范围内的时段信息
     * 用于时段冲突检查（可选功能）
     *
     * @param periodId 时段定义ID
     * @param startTime 开始时间（HH:mm）
     * @param endTime 结束时间（HH:mm）
     * @param tenantId 租户ID
     * @return 冲突的时段信息列表
     */
    @Select("<script>" +
            "SELECT * FROM inspection_time_slot " +
            "WHERE period_id = #{periodId} " +
            "AND tenant_id = #{tenantId} " +
            "AND deleted = 0 " +
            "AND slot_id != #{excludeSlotId} " +
            "AND (" +
            "  (is_cross_day = 0 AND " +
            "   ((start_time &lt;= #{startTime} AND end_time &gt; #{startTime}) OR " +
            "    (start_time &lt; #{endTime} AND end_time &gt;= #{endTime}) OR " +
            "    (start_time &gt;= #{startTime} AND end_time &lt;= #{endTime}))) " +
            "  OR " +
            "  (is_cross_day = 1 AND " +
            "   ((start_time &lt;= #{startTime} OR end_time &gt; #{startTime}) OR " +
            "    (start_time &lt; #{endTime} OR end_time &gt;= #{endTime}))) " +
            ") " +
            "ORDER BY order_num ASC" +
            "</script>")
    List<InspectionTimeSlot> selectTimeConflictSlots(@Param("periodId") Long periodId,
                                                    @Param("startTime") String startTime,
                                                    @Param("endTime") String endTime,
                                                    @Param("excludeSlotId") Long excludeSlotId,
                                                    @Param("tenantId") Long tenantId);

    /**
     * 查询指定顺序号范围的时段信息
     * 用于顺序号调整
     *
     * @param periodId 时段定义ID
     * @param minOrderNum 最小顺序号
     * @param maxOrderNum 最大顺序号
     * @param tenantId 租户ID
     * @return 时段信息列表
     */
    @Select("SELECT * FROM inspection_time_slot " +
            "WHERE period_id = #{periodId} " +
            "AND tenant_id = #{tenantId} " +
            "AND deleted = 0 " +
            "AND order_num >= #{minOrderNum} " +
            "AND order_num <= #{maxOrderNum} " +
            "ORDER BY order_num ASC")
    List<InspectionTimeSlot> selectByOrderNumRange(@Param("periodId") Long periodId,
                                                  @Param("minOrderNum") Integer minOrderNum,
                                                  @Param("maxOrderNum") Integer maxOrderNum,
                                                  @Param("tenantId") Long tenantId);

    /**
     * 更新顺序号
     * 用于上移下移功能
     *
     * @param slotId 时段信息ID
     * @param orderNum 新的顺序号
     * @param version 版本号（乐观锁）
     * @return 影响的行数
     */
    @Update("UPDATE inspection_time_slot " +
            "SET order_num = #{orderNum}, version = version + 1, update_time = CURRENT_TIMESTAMP " +
            "WHERE slot_id = #{slotId} AND version = #{version}")
    int updateOrderNum(@Param("slotId") Long slotId,
                      @Param("orderNum") Integer orderNum,
                      @Param("version") Integer version);

    /**
     * 查询所有跨天时段
     * 用于统计或特殊处理
     *
     * @param tenantId 租户ID
     * @return 跨天时段列表
     */
    @Select("SELECT * FROM inspection_time_slot " +
            "WHERE tenant_id = #{tenantId} " +
            "AND deleted = 0 " +
            "AND is_cross_day = 1 " +
            "ORDER BY period_id, order_num")
    List<InspectionTimeSlot> selectAllCrossDaySlots(@Param("tenantId") Long tenantId);

    /**
     * 查询所有非跨天时段
     * 用于统计或特殊处理
     *
     * @param tenantId 租户ID
     * @return 非跨天时段列表
     */
    @Select("SELECT * FROM inspection_time_slot " +
            "WHERE tenant_id = #{tenantId} " +
            "AND deleted = 0 " +
            "AND is_cross_day = 0 " +
            "ORDER BY period_id, order_num")
    List<InspectionTimeSlot> selectAllNonCrossDaySlots(@Param("tenantId") Long tenantId);

    /**
     * 统计时段信息总数（按租户）
     *
     * @param tenantId 租户ID
     * @return 时段信息总数
     */
    @Select("SELECT COUNT(*) FROM inspection_time_slot " +
            "WHERE tenant_id = #{tenantId} " +
            "AND deleted = 0")
    long countByTenantId(@Param("tenantId") Long tenantId);

    /**
     * 统计跨天时段总数（按租户）
     *
     * @param tenantId 租户ID
     * @return 跨天时段总数
     */
    @Select("SELECT COUNT(*) FROM inspection_time_slot " +
            "WHERE tenant_id = #{tenantId} " +
            "AND deleted = 0 " +
            "AND is_cross_day = 1")
    long countCrossDayByTenantId(@Param("tenantId") Long tenantId);

    /**
     * 查询最早的时段信息（按开始时间）
     * 用于时段紧密结合校验
     *
     * @param periodId 时段定义ID
     * @param tenantId 租户ID
     * @return 最早的时段信息
     */
    @Select("SELECT * FROM inspection_time_slot " +
            "WHERE period_id = #{periodId} " +
            "AND tenant_id = #{tenantId} " +
            "AND deleted = 0 " +
            "ORDER BY order_num ASC " +
            "LIMIT 1")
    InspectionTimeSlot selectFirstSlot(@Param("periodId") Long periodId, @Param("tenantId") Long tenantId);

    /**
     * 查询最晚的时段信息（按结束时间）
     * 用于时段紧密结合校验
     *
     * @param periodId 时段定义ID
     * @param tenantId 租户ID
     * @return 最晚的时段信息
     */
    @Select("SELECT * FROM inspection_time_slot " +
            "WHERE period_id = #{periodId} " +
            "AND tenant_id = #{tenantId} " +
            "AND deleted = 0 " +
            "ORDER BY order_num DESC " +
            "LIMIT 1")
    InspectionTimeSlot selectLastSlot(@Param("periodId") Long periodId, @Param("tenantId") Long tenantId);

    /**
     * 查询指定顺序号的下一个时段信息
     * 用于时段紧密结合校验
     *
     * @param periodId 时段定义ID
     * @param currentOrderNum 当前顺序号
     * @param tenantId 租户ID
     * @return 下一个时段信息
     */
    @Select("SELECT * FROM inspection_time_slot " +
            "WHERE period_id = #{periodId} " +
            "AND tenant_id = #{tenantId} " +
            "AND deleted = 0 " +
            "AND order_num > #{currentOrderNum} " +
            "ORDER BY order_num ASC " +
            "LIMIT 1")
    InspectionTimeSlot selectNextSlot(@Param("periodId") Long periodId,
                                     @Param("currentOrderNum") Integer currentOrderNum,
                                     @Param("tenantId") Long tenantId);

    /**
     * 查询指定顺序号的上一个时段信息
     * 用于时段紧密结合校验
     *
     * @param periodId 时段定义ID
     * @param currentOrderNum 当前顺序号
     * @param tenantId 租户ID
     * @return 上一个时段信息
     */
    @Select("SELECT * FROM inspection_time_slot " +
            "WHERE period_id = #{periodId} " +
            "AND tenant_id = #{tenantId} " +
            "AND deleted = 0 " +
            "AND order_num < #{currentOrderNum} " +
            "ORDER BY order_num DESC " +
            "LIMIT 1")
    InspectionTimeSlot selectPrevSlot(@Param("periodId") Long periodId,
                                     @Param("currentOrderNum") Integer currentOrderNum,
                                     @Param("tenantId") Long tenantId);
}