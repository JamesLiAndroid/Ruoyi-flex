package com.ruoyi.inspection.service;

import com.mybatisflex.core.service.IService;
import com.ruoyi.common.orm.core.page.PageQuery;
import com.ruoyi.common.orm.core.page.TableDataInfo;
import com.ruoyi.inspection.domain.bo.InspectionCycleBo;
import com.ruoyi.inspection.domain.vo.InspectionCycleVo;

import java.util.List;

/**
 * 巡检周期Service接口
 *
 * 提供巡检周期相关的业务逻辑，包括：
 * - 基础CRUD操作（继承IService）
 * - 业务逻辑处理（删除保护、名称唯一性、锁定机制）
 * - 多租户支持（自动处理tenant_id）
 * - 乐观锁并发控制（自动处理version）
 *
 * @author James (Developer Agent)
 * @date 2025-11-16
 */
public interface IInspectionCycleService extends IService<com.ruoyi.inspection.domain.InspectionCycle> {

    /**
     * 查询巡检周期分页列表
     *
     * @param pageQuery 分页查询参数
     * @param cycleName 周期名称（可选，模糊查询）
     * @param cycleType 周期类型（可选）
     * @param deptId 部门ID（可选）
     * @param isEnabled 是否启用（可选）
     * @param beginCreateTime 开始创建时间（可选，格式：yyyy-MM-dd）
     * @param endCreateTime 结束创建时间（可选，格式：yyyy-MM-dd）
     * @return 分页结果
     */
    TableDataInfo<InspectionCycleVo> listCycles(PageQuery pageQuery, String cycleName, String cycleType, Long deptId, Integer isEnabled, String beginCreateTime, String endCreateTime);

    /**
     * 查询巡检周期列表（不分页）
     *
     * @param cycleName 周期名称（模糊查询）
     * @param cycleType 周期类型
     * @param isEnabled 是否启用
     * @return 周期列表
     */
    List<InspectionCycleVo> listAllCycles(String cycleName, String cycleType, Integer isEnabled);

    /**
     * 新增巡检周期
     *
     * @param bo 周期业务对象
     * @return 周期ID
     */
    Long createCycle(InspectionCycleBo bo);

    /**
     * 修改巡检周期
     *
     * @param bo 周期业务对象
     */
    void updateCycle(InspectionCycleBo bo);

    /**
     * 删除巡检周期
     * 包含删除保护逻辑，检查是否被巡检任务引用
     *
     * @param cycleId 周期ID
     */
    void deleteCycle(Long cycleId);

    /**
     * 批量删除巡检周期
     * 包含删除保护逻辑，逐个检查引用
     *
     * @param cycleIds 周期ID列表
     */
    void batchDeleteCycles(List<Long> cycleIds);

    /**
     * 获取周期详情
     * 包含关联的时段定义信息
     *
     * @param cycleId 周期ID
     * @return 周期详情
     */
    InspectionCycleVo getCycleDetail(Long cycleId);

    /**
     * 获取周期基本信息
     * 不包含关联信息
     *
     * @param cycleId 周期ID
     * @return 周期基本信息
     */
    InspectionCycleVo getCycleBasic(Long cycleId);

    /**
     * 查询引用该周期的任务列表
     * 用于删除保护时显示引用信息
     *
     * @param cycleId 周期ID
     * @return 任务名称列表
     */
    List<String> getReferencedTasks(Long cycleId);

    /**
     * 检查周期是否被引用
     * 用于删除保护逻辑
     *
     * @param cycleId 周期ID
     * @return 是否被引用
     */
    boolean isReferenced(Long cycleId);

    /**
     * 检查周期名称是否唯一
     * 用于新增和修改时的名称唯一性校验
     *
     * @param cycleName 周期名称
     * @param excludeCycleId 排除的周期ID（修改时排除自身）
     * @return 是否唯一
     */
    boolean isCycleNameUnique(String cycleName, Long excludeCycleId);

    /**
     * 增加周期锁定计数
     * 原子性操作，任务生成时调用
     *
     * @param cycleId 周期ID
     * @param version 版本号（乐观锁）
     * @return 是否成功
     */
    boolean lockCycle(Long cycleId, Integer version);

    /**
     * 减少周期锁定计数
     * 原子性操作，任务完成或删除时调用
     *
     * @param cycleId 周期ID
     * @param version 版本号（乐观锁）
     * @return 是否成功
     */
    boolean unlockCycle(Long cycleId, Integer version);

    /**
     * 获取周期锁定状态
     *
     * @param cycleId 周期ID
     * @return 锁定状态信息
     */
    InspectionCycleVo getLockStatus(Long cycleId);

    /**
     * 切换周期启用状态
     *
     * @param cycleId 周期ID
     * @param isEnabled 启用状态
     * @param version 版本号（乐观锁）
     */
    void toggleStatus(Long cycleId, Integer isEnabled, Integer version);

    /**
     * 统计周期数量（按租户）
     *
     * @return 周期数量
     */
    long countCycles();

    /**
     * 获取周期类型列表
     * 用于下拉选择框的数据源
     *
     * @return 周期类型列表
     */
    List<String> getCycleTypes();

    /**
     * 验证周期数据
     * 在新增或修改前进行数据验证
     *
     * @param bo 周期业务对象
     */
    void validateCycle(InspectionCycleBo bo);

    /**
     * 构建查询条件
     * 根据前端参数构建查询条件
     *
     * @param cycleName 周期名称
     * @param cycleType 周期类型
     * @param isEnabled 是否启用
     * @return 查询条件
     */
    com.ruoyi.inspection.domain.InspectionCycle buildQueryCondition(String cycleName, String cycleType, Integer isEnabled);

    /**
     * 转换VO对象
     * 将实体对象转换为视图对象
     *
     * @param cycle 周期实体
     * @return 周期视图对象
     */
    InspectionCycleVo convertToVo(com.ruoyi.inspection.domain.InspectionCycle cycle);

    /**
     * 转换VO列表
     * 将实体列表转换为视图对象列表
     *
     * @param cycles 周期实体列表
     * @return 周期视图对象列表
     */
    List<InspectionCycleVo> convertToVoList(List<com.ruoyi.inspection.domain.InspectionCycle> cycles);

    /**
     * 转换BO对象
     * 将业务对象转换为实体对象
     *
     * @param bo 周期业务对象
     * @return 周期实体
     */
    com.ruoyi.inspection.domain.InspectionCycle convertToEntity(InspectionCycleBo bo);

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
     * 刷新周期相关的缓存数据
     */
    void refreshCache();

    /**
     * 清理缓存
     * 清理周期相关的缓存数据
     */
    void clearCache();

    /**
     * 预览周期执行日期
     * 根据周期配置计算未来的执行日期列表
     *
     * @param cycleId 周期ID
     * @param previewCount 预览数量（默认10，最大100）
     * @return 预览结果
     */
    com.ruoyi.inspection.domain.vo.CyclePreviewVo previewCycle(Long cycleId, Integer previewCount);
}
