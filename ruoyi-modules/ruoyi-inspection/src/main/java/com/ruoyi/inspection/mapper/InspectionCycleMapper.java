package com.ruoyi.inspection.mapper;

import com.mybatisflex.core.BaseMapper;
import com.ruoyi.inspection.domain.InspectionCycle;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 巡检周期Mapper接口
 *
 * 提供巡检周期相关的数据库操作，包括：
 * - 基础CRUD操作（继承BaseMapper）
 * - 分页查询（支持条件筛选）
 * - 锁定/解锁机制（incrementLockCount、decrementLockCount）
 * - 引用检查（countReferencedTasks）
 * - 名称唯一性校验
 *
 * @author James (Developer Agent)
 * @date 2025-11-16
 */
@Mapper
public interface InspectionCycleMapper extends BaseMapper<InspectionCycle> {

    /**
     * 查询所有巡检周期（按创建时间倒序）
     * 支持多租户隔离，自动添加tenant_id和is_deleted=0过滤
     *
     * @param tenantId 租户ID
     * @return 巡检周期列表
     */
    @Select("SELECT * FROM inspection_cycle " +
            "WHERE tenant_id = #{tenantId} AND is_deleted = 0 " +
            "ORDER BY create_time DESC")
    List<InspectionCycle> selectAllByTenantId(@Param("tenantId") Long tenantId);

    /**
     * 根据名称查询巡检周期
     * 用于名称唯一性校验
     *
     * @param cycleName 周期名称
     * @param tenantId 租户ID
     * @param excludeCycleId 排除的周期ID（修改时排除自身）
     * @return 匹配的周期数量
     */
    @Select("SELECT COUNT(*) FROM inspection_cycle " +
            "WHERE cycle_name = #{cycleName} " +
            "AND tenant_id = #{tenantId} " +
            "AND is_deleted = 0 " +
            "AND cycle_id != #{excludeCycleId}")
    int countByName(@Param("cycleName") String cycleName,
                    @Param("tenantId") Long tenantId,
                    @Param("excludeCycleId") Long excludeCycleId);

    /**
     * 检查周期名称是否存在（新增时使用）
     *
     * @param cycleName 周期名称
     * @param tenantId 租户ID
     * @return 是否存在同名周期
     */
    default boolean existsByName(String cycleName, Long tenantId) {
        return countByName(cycleName, tenantId, -1L) > 0;
    }

    /**
     * 增加周期锁定计数
     * 原子性操作：lock_count = lock_count + 1
     * 用于任务生成时锁定周期配置
     *
     * @param cycleId 周期ID
     * @param version 版本号（乐观锁）
     * @param tenantId 租户ID
     * @return 影响的行数（成功返回1，失败返回0）
     */
    @Select("UPDATE inspection_cycle " +
            "SET lock_count = lock_count + 1 " +
            "WHERE cycle_id = #{cycleId} " +
            "AND version = #{version} " +
            "AND tenant_id = #{tenantId} " +
            "AND is_deleted = 0")
    int incrementLockCount(@Param("cycleId") Long cycleId,
                           @Param("version") Integer version,
                           @Param("tenantId") Long tenantId);

    /**
     * 减少周期锁定计数
     * 原子性操作：lock_count = lock_count - 1
     * 用于任务完成或删除时解锁周期配置
     *
     * @param cycleId 周期ID
     * @param version 版本号（乐观锁）
     * @param tenantId 租户ID
     * @return 影响的行数（成功返回1，失败返回0）
     */
    @Select("UPDATE inspection_cycle " +
            "SET lock_count = lock_count - 1 " +
            "WHERE cycle_id = #{cycleId} " +
            "AND version = #{version} " +
            "AND tenant_id = #{tenantId} " +
            "AND lock_count > 0 " +
            "AND is_deleted = 0")
    int decrementLockCount(@Param("cycleId") Long cycleId,
                           @Param("version") Integer version,
                           @Param("tenantId") Long tenantId);

    /**
     * 查询周期的引用任务数量
     * 用于删除保护，检查是否有关联的巡检任务
     *
     * @param cycleId 周期ID
     * @param tenantId 租户ID
     * @return 引用任务数量
     */
    @Select("SELECT COUNT(*) FROM inspection_task " +
            "WHERE cycle_id = #{cycleId} " +
            "AND tenant_id = #{tenantId} " +
            "AND deleted = 0")
    int countReferencedTasks(@Param("cycleId") Long cycleId, @Param("tenantId") Long tenantId);

    /**
     * 查询引用该周期的任务列表
     * 用于删除保护时显示引用信息
     *
     * @param cycleId 周期ID
     * @param tenantId 租户ID
     * @return 任务名称列表
     */
    @Select("SELECT task_name FROM inspection_task " +
            "WHERE cycle_id = #{cycleId} " +
            "AND tenant_id = #{tenantId} " +
            "AND deleted = 0 " +
            "ORDER BY task_name")
    List<String> selectReferencedTaskNames(@Param("cycleId") Long cycleId, @Param("tenantId") Long tenantId);

    /**
     * 根据ID查询周期（带悲观锁）
     * 用于并发场景下的更新操作
     *
     * @param cycleId 周期ID
     * @return 周期对象
     */
    @Select("SELECT * FROM inspection_cycle " +
            "WHERE cycle_id = #{cycleId} " +
            "FOR UPDATE")
    InspectionCycle selectByIdForUpdate(@Param("cycleId") Long cycleId);

    /**
     * 根据ID查询周期
     * 用于详情查询
     *
     * @param cycleId 周期ID
     * @return 周期对象
     */
    @Select("SELECT * FROM inspection_cycle " +
            "WHERE cycle_id = #{cycleId} " +
            "AND is_deleted = 0")
    InspectionCycle selectById(@Param("cycleId") Long cycleId);

    /**
     * 查询周期列表（支持条件查询和分页）
     * 支持按周期名称、类型、部门、启用状态、时间范围筛选
     *
     * @param cycleName 周期名称（模糊查询）
     * @param cycleType 周期类型
     * @param deptId 部门ID
     * @param isEnabled 是否启用
     * @param beginCreateTime 开始创建时间（格式：yyyy-MM-dd）
     * @param endCreateTime 结束创建时间（格式：yyyy-MM-dd）
     * @param tenantId 租户ID
     * @return 周期列表
     */
    @Select("<script>" +
            "SELECT * FROM inspection_cycle " +
            "WHERE tenant_id = #{tenantId} AND is_deleted = 0 " +
            "<if test='cycleName != null and cycleName != \"\"'>" +
            "AND cycle_name LIKE CONCAT('%', #{cycleName}, '%') " +
            "</if>" +
            "<if test='cycleType != null and cycleType != \"\"'>" +
            "AND cycle_type = #{cycleType} " +
            "</if>" +
            "<if test='isEnabled != null'>" +
            "AND is_enabled = #{isEnabled} " +
            "</if>" +
            "<if test='beginCreateTime != null and beginCreateTime != \"\"'>" +
            "AND create_time &gt;= #{beginCreateTime}::timestamp " +
            "</if>" +
            "<if test='endCreateTime != null and endCreateTime != \"\"'>" +
            "AND create_time &lt; #{endCreateTime}::timestamp + interval '1 day' " +
            "</if>" +
            "ORDER BY create_time DESC" +
            "</script>")
    List<InspectionCycle> selectListByConditions(@Param("cycleName") String cycleName,
                                                @Param("cycleType") String cycleType,
                                                @Param("deptId") Long deptId,
                                                @Param("isEnabled") Integer isEnabled,
                                                @Param("beginCreateTime") String beginCreateTime,
                                                @Param("endCreateTime") String endCreateTime,
                                                @Param("tenantId") Long tenantId);

    /**
     * 批量删除周期（逻辑删除）
     * 更新is_deleted字段为1
     *
     * @param cycleIds 周期ID列表
     * @param tenantId 租户ID
     * @param deleteBy 删除人ID
     * @return 影响的行数
     */
    @Select("<script>" +
            "UPDATE inspection_cycle " +
            "SET is_deleted = 1, " +
            "delete_time = CURRENT_TIMESTAMP, " +
            "update_time = CURRENT_TIMESTAMP, " +
            "delete_by = #{deleteBy} " +
            "WHERE cycle_id IN " +
            "<foreach collection='cycleIds' item='id' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach> " +
            "AND tenant_id = #{tenantId} " +
            "AND is_deleted = 0 " +
            "AND lock_count = 0" +
            "</script>")
    int batchDeleteByIds(@Param("cycleIds") List<Long> cycleIds,
                         @Param("tenantId") Long tenantId,
                         @Param("deleteBy") Long deleteBy);

    /**
     * 统计周期数量（按租户）
     *
     * @param tenantId 租户ID
     * @return 周期数量
     */
    @Select("SELECT COUNT(*) FROM inspection_cycle " +
            "WHERE tenant_id = #{tenantId} AND is_deleted = 0")
    long countByTenantId(@Param("tenantId") Long tenantId);

    /**
     * 查询部门名称列表
     * 用于前端显示，将部门ID数组转换为名称字符串
     *
     * @param deptIds 部门ID列表
     * @param tenantId 租户ID
     * @return 部门名称列表
     */
    @Select("<script>" +
            "SELECT dept_name FROM sys_dept " +
            "WHERE dept_id IN " +
            "<foreach collection='deptIds' item='id' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach> " +
            "AND tenant_id = #{tenantId} " +
            "ORDER BY dept_name" +
            "</script>")
    List<String> selectDeptNamesByIds(@Param("deptIds") List<Long> deptIds,
                                      @Param("tenantId") Long tenantId);

    /**
     * 查询路线数量
     * 用于前端显示，计算关联路线数量
     *
     * @param routeIds 路线ID列表
     * @param tenantId 租户ID
     * @return 路线数量
     */
    @Select("<script>" +
            "SELECT COUNT(*) FROM inspection_route " +
            "WHERE route_id IN " +
            "<foreach collection='routeIds' item='id' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach> " +
            "AND tenant_id = #{tenantId} " +
            "AND deleted = 0" +
            "</script>")
    int countRoutesByIds(@Param("routeIds") List<Long> routeIds,
                         @Param("tenantId") Long tenantId);

    /**
     * 获取数据字典标签
     * 用于获取周期类型的显示名称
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
     * 获取数据字典所有值
     * 用于获取周期类型的所有可选项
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
