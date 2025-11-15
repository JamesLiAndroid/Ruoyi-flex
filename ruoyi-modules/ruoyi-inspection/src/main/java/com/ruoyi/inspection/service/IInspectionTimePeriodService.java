package com.ruoyi.inspection.service;

import com.mybatisflex.core.service.IService;
import com.ruoyi.common.orm.core.page.PageQuery;
import com.ruoyi.common.orm.core.page.TableDataInfo;
import com.ruoyi.inspection.domain.bo.InspectionTimePeriodBo;
import com.ruoyi.inspection.domain.InspectionTimePeriod;
import com.ruoyi.inspection.domain.vo.InspectionTimePeriodVo;

import java.util.List;

/**
 * 时段定义Service接口
 *
 * 提供时段定义相关的业务逻辑，包括：
 * - 基础CRUD操作（继承IService）
 * - 业务逻辑处理（删除保护、名称唯一性等）
 * - 多租户支持（自动处理tenant_id）
 * - 乐观锁并发控制（自动处理version）
 *
 * @author James (Developer Agent)
 * @date 2025-11-13
 */
public interface IInspectionTimePeriodService extends IService<InspectionTimePeriod> {

    /**
     * 查询时段定义分页列表
     *
     * @param pageQuery 分页查询参数
     * @param periodName 时段名称（可选，模糊查询）
     * @param periodCategory 时段类别（可选）
     * @param beginCreateTime 开始创建时间（可选，格式：yyyy-MM-dd）
     * @param endCreateTime 结束创建时间（可选，格式：yyyy-MM-dd）
     * @return 分页结果
     */
    TableDataInfo<InspectionTimePeriodVo> listTimePeriods(PageQuery pageQuery, String periodName, String periodCategory, String beginCreateTime, String endCreateTime);

    /**
     * 查询时段定义列表（不分页）
     *
     * @param periodName 时段名称（模糊查询）
     * @param periodCategory 时段类别
     * @return 时段定义列表
     */
    List<InspectionTimePeriodVo> listAllTimePeriods(String periodName, String periodCategory);

    /**
     * 新增时段定义
     *
     * @param bo 时段定义业务对象
     * @return 时段定义ID
     */
    Long createTimePeriod(InspectionTimePeriodBo bo);

    /**
     * 修改时段定义
     *
     * @param bo 时段定义业务对象
     */
    void updateTimePeriod(InspectionTimePeriodBo bo);

    /**
     * 删除时段定义
     * 包含删除保护逻辑，检查是否被巡检周期引用
     *
     * @param periodId 时段定义ID
     */
    void deleteTimePeriod(Long periodId);

    /**
     * 批量删除时段定义
     * 包含删除保护逻辑，逐个检查引用
     *
     * @param periodIds 时段定义ID列表
     */
    void batchDeleteTimePeriod(List<Long> periodIds);

    /**
     * 获取时段定义详情
     * 包含关联的时段信息列表
     *
     * @param periodId 时段定义ID
     * @return 时段定义详情
     */
    InspectionTimePeriodVo getTimePeriodDetail(Long periodId);

    /**
     * 获取时段定义基本信息
     * 不包含关联的时段信息
     *
     * @param periodId 时段定义ID
     * @return 时段定义基本信息
     */
    InspectionTimePeriodVo getTimePeriodBasic(Long periodId);

    /**
     * 查询引用的巡检周期列表
     * 用于删除保护时显示引用信息
     *
     * @param periodId 时段定义ID
     * @return 巡检周期名称列表
     */
    List<String> getReferencedCycles(Long periodId);

    /**
     * 检查时段定义是否被引用
     * 用于删除保护逻辑
     *
     * @param periodId 时段定义ID
     * @return 是否被引用
     */
    boolean isReferenced(Long periodId);

    /**
     * 检查时段名称是否唯一
     * 用于新增和修改时的名称唯一性校验
     *
     * @param periodName 时段名称
     * @param excludePeriodId 排除的时段定义ID（修改时排除自身）
     * @return 是否唯一
     */
    boolean isPeriodNameUnique(String periodName, Long excludePeriodId);

    /**
     * 获取时段类别列表
     * 用于下拉选择框的数据源
     *
     * @return 时段类别列表
     */
    List<String> getPeriodCategories();

    /**
     * 统计时段定义数量（按租户）
     *
     * @return 时段定义数量
     */
    long countTimePeriods();

    /**
     * 获取时段定义统计信息
     * 包含时段信息数量等统计信息
     *
     * @param periodId 时段定义ID
     * @return 统计信息
     */
    InspectionTimePeriodVo getTimePeriodStatistics(Long periodId);

    /**
     * 验证时段定义数据
     * 在新增或修改前进行数据验证
     *
     * @param bo 时段定义业务对象
     */
    void validateTimePeriod(InspectionTimePeriodBo bo);

    /**
     * 构建查询条件
     * 根据前端参数构建查询条件
     *
     * @param periodName 时段名称
     * @param periodCategory 时段类别
     * @return 查询条件
     */
    InspectionTimePeriod buildQueryCondition(String periodName, String periodCategory);

    /**
     * 转换VO对象
     * 将实体对象转换为视图对象
     *
     * @param period 时段定义实体
     * @return 时段定义视图对象
     */
    InspectionTimePeriodVo convertToVo(InspectionTimePeriod period);

    /**
     * 转换VO列表
     * 将实体列表转换为视图对象列表
     *
     * @param periods 时段定义实体列表
     * @return 时段定义视图对象列表
     */
    List<InspectionTimePeriodVo> convertToVoList(List<InspectionTimePeriod> periods);

    /**
     * 转换BO对象
     * 将业务对象转换为实体对象
     *
     * @param bo 时段定义业务对象
     * @return 时段定义实体
     */
    InspectionTimePeriod convertToEntity(InspectionTimePeriodBo bo);

    /**
     * 获取当前租户ID
     * 从登录用户上下文中获取
     *
     * @return 当前租户ID
     */
    Long getCurrentTenantId();

    /**
     * 获取当前用户ID
     * 从登录用户上下文中获取
     *
     * @return 当前用户ID
     */
    Long getCurrentUserId();

    /**
     * 获取数据字典标签
     * 根据字典类型和值获取显示标签
     *
     * @param dictType 字典类型
     * @param dictValue 字典值
     * @return 字典标签
     */
    String getDictLabel(String dictType, String dictValue);

    /**
     * 获取数据字典值列表
     * 根据字典类型获取所有值
     *
     * @param dictType 字典类型
     * @return 字典值列表
     */
    List<String> getDictValues(String dictType);

    /**
     * 刷新缓存
     * 刷新时段定义相关的缓存数据
     */
    void refreshCache();

    /**
     * 清理缓存
     * 清理时段定义相关的缓存数据
     */
    void clearCache();
}