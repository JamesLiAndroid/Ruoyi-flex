package com.ruoyi.inspection.mapper;

import com.mybatisflex.core.BaseMapper;
import com.ruoyi.inspection.domain.InspectionTimePeriod;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 时段定义Mapper接口
 *
 * 提供时段定义相关的数据库操作，包括：
 * - 基础CRUD操作（继承BaseMapper）
 * - 自定义查询方法（多租户支持）
 * - 业务相关查询（引用检查、名称唯一性等）
 *
 * @author James (Developer Agent)
 * @date 2025-11-13
 */
@Mapper
public interface InspectionTimePeriodMapper extends BaseMapper<InspectionTimePeriod> {

    /**
     * 查询所有时段定义（按创建时间倒序）
     * 支持多租户隔离，自动添加tenant_id过滤
     *
     * @param tenantId 租户ID
     * @return 时段定义列表
     */
    @Select("SELECT * FROM inspection_time_period " +
            "WHERE tenant_id = #{tenantId} AND deleted = 0 " +
            "ORDER BY create_time DESC")
    List<InspectionTimePeriod> selectAllByTenantId(@Param("tenantId") Long tenantId);

    /**
     * 根据名称查询时段定义
     * 用于名称唯一性校验
     *
     * @param periodName 时段名称
     * @param tenantId 租户ID
     * @param excludePeriodId 排除的时段定义ID（修改时排除自身）
     * @return 匹配的时段定义数量
     */
    @Select("SELECT COUNT(*) FROM inspection_time_period " +
            "WHERE period_name = #{periodName} " +
            "AND tenant_id = #{tenantId} " +
            "AND deleted = 0 " +
            "AND period_id != #{excludePeriodId}")
    int countByName(@Param("periodName") String periodName,
                    @Param("tenantId") Long tenantId,
                    @Param("excludePeriodId") Long excludePeriodId);

    /**
     * 检查时段名称是否存在（新增时使用）
     *
     * @param periodName 时段名称
     * @param tenantId 租户ID
     * @return 是否存在同名时段定义
     */
    default boolean existsByName(String periodName, Long tenantId) {
        return countByName(periodName, tenantId, -1L) > 0;
    }

    /**
     * 增加时段锁定计数
     * 原子性操作：lock_count = lock_count + 1
     * 用于任务生成时锁定时段配置
     *
     * @param periodId 时段ID
     * @param version 版本号（乐观锁）
     * @return 影响的行数（成功返回1，失败返回0）
     */
    @Select("UPDATE inspection_time_period " +
            "SET lock_count = lock_count + 1, " +
            "    version = version + 1, " +
            "    update_time = CURRENT_TIMESTAMP " +
            "WHERE period_id = #{periodId} " +
            "AND version = #{version} " +
            "AND deleted = 0")
    int incrementLockCount(@Param("periodId") Long periodId,
                           @Param("version") Integer version);

    /**
     * 减少时段锁定计数
     * 原子性操作：lock_count = lock_count - 1
     * 用于任务完成或删除时解锁时段配置
     *
     * @param periodId 时段ID
     * @param version 版本号（乐观锁）
     * @return 影响的行数（成功返回1，失败返回0）
     */
    @Select("UPDATE inspection_time_period " +
            "SET lock_count = CASE WHEN lock_count > 0 THEN lock_count - 1 ELSE 0 END, " +
            "    version = version + 1, " +
            "    update_time = CURRENT_TIMESTAMP " +
            "WHERE period_id = #{periodId} " +
            "AND version = #{version} " +
            "AND deleted = 0")
    int decrementLockCount(@Param("periodId") Long periodId,
                           @Param("version") Integer version);

    /**
     * 查询时段定义的引用计数
     * 用于删除保护，检查是否被巡检周期引用
     *
     * @param periodId 时段定义ID
     * @param tenantId 租户ID
     * @return 引用计数
     */
    @Select("SELECT COUNT(*) FROM inspection_cycle " +
            "WHERE period_id = #{periodId} " +
            "AND tenant_id = #{tenantId} " +
            "AND deleted = 0")
    int countReferences(@Param("periodId") Long periodId, @Param("tenantId") Long tenantId);

    /**
     * 查询引用的巡检周期名称列表
     * 用于删除保护时显示引用信息
     *
     * @param periodId 时段定义ID
     * @param tenantId 租户ID
     * @return 巡检周期名称列表
     */
    @Select("SELECT cycle_name FROM inspection_cycle " +
            "WHERE period_id = #{periodId} " +
            "AND tenant_id = #{tenantId} " +
            "AND deleted = 0 " +
            "ORDER BY cycle_name")
    List<String> selectReferencedCycleNames(@Param("periodId") Long periodId, @Param("tenantId") Long tenantId);

    /**
     * 根据ID查询时段定义（带悲观锁）
     * 用于并发场景下的更新操作
     *
     * @param periodId 时段定义ID
     * @return 时段定义对象
     */
    @Select("SELECT * FROM inspection_time_period " +
            "WHERE period_id = #{periodId} " +
            "FOR UPDATE")
    InspectionTimePeriod selectByIdForUpdate(@Param("periodId") Long periodId);

    /**
     * 查询时段定义列表（支持条件查询）
     * 支持按名称模糊查询、按类别筛选、按时间范围筛选
     *
     * @param periodName 时段名称（模糊查询）
     * @param periodCategory 时段类别
     * @param beginCreateTime 开始创建时间（格式：yyyy-MM-dd）
     * @param endCreateTime 结束创建时间（格式：yyyy-MM-dd）
     * @param tenantId 租户ID
     * @return 时段定义列表
     */
    @Select("<script>" +
            "SELECT * FROM inspection_time_period " +
            "WHERE tenant_id = #{tenantId} AND deleted = 0 " +
            "<if test='periodName != null and periodName != \"\"'>" +
            "AND period_name LIKE CONCAT('%', #{periodName}, '%') " +
            "</if>" +
            "<if test='periodCategory != null and periodCategory != \"\"'>" +
            "AND period_category = #{periodCategory} " +
            "</if>" +
            "<if test='beginCreateTime != null and beginCreateTime != \"\"'>" +
            "AND create_time &gt;= #{beginCreateTime}::timestamp " +
            "</if>" +
            "<if test='endCreateTime != null and endCreateTime != \"\"'>" +
            "AND create_time &lt; #{endCreateTime}::timestamp + interval '1 day' " +
            "</if>" +
            "ORDER BY create_time DESC" +
            "</script>")
    List<InspectionTimePeriod> selectListByConditions(@Param("periodName") String periodName,
                                                     @Param("periodCategory") String periodCategory,
                                                     @Param("beginCreateTime") String beginCreateTime,
                                                     @Param("endCreateTime") String endCreateTime,
                                                     @Param("tenantId") Long tenantId);

    /**
     * 批量删除时段定义（逻辑删除）
     * 更新deleted字段为1
     *
     * @param periodIds 时段定义ID列表
     * @param tenantId 租户ID
     * @return 影响的行数
     */
    @Select("<script>" +
            "UPDATE inspection_time_period " +
            "SET deleted = 1, update_time = CURRENT_TIMESTAMP " +
            "WHERE period_id IN " +
            "<foreach collection='periodIds' item='id' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach> " +
            "AND tenant_id = #{tenantId}" +
            "</script>")
    int batchDeleteByIds(@Param("periodIds") List<Long> periodIds, @Param("tenantId") Long tenantId);

    /**
     * 统计时段定义数量（按租户）
     *
     * @param tenantId 租户ID
     * @return 时段定义数量
     */
    @Select("SELECT COUNT(*) FROM inspection_time_period " +
            "WHERE tenant_id = #{tenantId} AND deleted = 0")
    long countByTenantId(@Param("tenantId") Long tenantId);

    /**
     * 查询所有有效的时段类别
     * 用于下拉选择框的数据源
     *
     * @param tenantId 租户ID
     * @return 时段类别列表
     */
    @Select("SELECT DISTINCT period_category FROM inspection_time_period " +
            "WHERE tenant_id = #{tenantId} AND deleted = 0 " +
            "ORDER BY period_category")
    List<String> selectDistinctCategories(@Param("tenantId") Long tenantId);

    /**
     * 查询数据字典标签
     * 用于获取时段类别的显示名称
     *
     * @param dictType 字典类型
     * @param dictValue 字典值
     * @param tenantId 租户ID
     * @return 字典标签
     */
    @Select("SELECT dict_label FROM sys_dict_data " +
            "WHERE dict_type = #{dictType} " +
            "AND dict_value = #{dictValue} " +
            "AND tenant_id = #{tenantId} " +
            "ORDER BY dict_sort " +
            "LIMIT 1")
    String selectDictLabel(@Param("dictType") String dictType,
                          @Param("dictValue") String dictValue,
                          @Param("tenantId") Long tenantId);

    /**
     * 查询数据字典所有值
     * 用于获取时段类别的所有可选项
     *
     * @param dictType 字典类型
     * @param tenantId 租户ID
     * @return 字典值列表
     */
    @Select("SELECT dict_value FROM sys_dict_data " +
            "WHERE dict_type = #{dictType} " +
            "AND tenant_id = #{tenantId} " +
            "ORDER BY dict_sort")
    List<String> selectDictValues(@Param("dictType") String dictType,
                                  @Param("tenantId") Long tenantId);
}