package com.ruoyi.inspection.service;

import com.mybatisflex.core.service.IService;
import com.ruoyi.inspection.domain.bo.BatchGenerateSlotBo;
import com.ruoyi.inspection.domain.bo.InspectionTimeSlotBo;
import com.ruoyi.inspection.domain.InspectionTimeSlot;
import com.ruoyi.inspection.domain.vo.InspectionTimeSlotVo;
import com.ruoyi.inspection.domain.vo.TimeSlotPreviewVo;

import java.util.List;

/**
 * 时段信息服务接口
 *
 * 提供时段信息相关的业务逻辑，包括：
 * - 基础CRUD操作（继承IService）
 * - 批量生成算法（核心功能）
 * - 上移下移功能（顺序调整）
 * - 跨天时段判断逻辑
 * - 多租户支持（自动处理tenant_id）
 * - 乐观锁并发控制（自动处理version）
 *
 * @author James (Developer Agent)
 * @date 2025-11-13
 */
public interface IInspectionTimeSlotService extends IService<InspectionTimeSlot> {

    /**
     * 查询时段定义的所有时段信息（按顺序号排序）
     *
     * @param periodId 时段定义ID
     * @return 时段信息列表
     */
    List<InspectionTimeSlotVo> listSlotsByPeriodId(Long periodId);

    /**
     * 查询时段定义的所有时段信息（包含详情）
     *
     * @param periodId 时段定义ID
     * @return 时段信息列表（包含跨天标识）
     */
    List<InspectionTimeSlotVo> listSlotsDetailByPeriodId(Long periodId);

    /**
     * 新增时段信息
     *
     * @param bo 时段信息业务对象
     * @return 时段信息ID
     */
    Long createTimeSlot(InspectionTimeSlotBo bo);

    /**
     * 修改时段信息
     *
     * @param bo 时段信息业务对象
     */
    void updateTimeSlot(InspectionTimeSlotBo bo);

    /**
     * 删除时段信息
     *
     * @param slotId 时段信息ID
     */
    void deleteTimeSlot(Long slotId);

    /**
     * 批量删除时段信息
     *
     * @param slotIds 时段信息ID列表
     */
    void batchDeleteTimeSlot(List<Long> slotIds);

    /**
     * 上移时段信息
     * 与上一个时段交换顺序号
     *
     * @param slotId 时段信息ID
     */
    void moveUp(Long slotId);

    /**
     * 下移时段信息
     * 与下一个时段交换顺序号
     *
     * @param slotId 时段信息ID
     */
    void moveDown(Long slotId);

    /**
     * 批量生成时段信息预览
     * 根据参数生成预览列表，不保存到数据库
     *
     * @param bo 批量生成参数
     * @return 预览列表
     */
    List<TimeSlotPreviewVo> batchGeneratePreview(BatchGenerateSlotBo bo);

    /**
     * 批量生成时段信息并保存
     * 根据参数生成时段信息并保存到数据库
     *
     * @param bo 批量生成参数
     */
    void batchGenerateSave(BatchGenerateSlotBo bo);

    /**
     * 获取时段信息详情
     *
     * @param slotId 时段信息ID
     * @return 时段信息详情
     */
    InspectionTimeSlotVo getTimeSlotDetail(Long slotId);

    /**
     * 获取下一个顺序号
     * 用于新增时段信息时自动生成顺序号
     *
     * @param periodId 时段定义ID
     * @return 下一个顺序号
     */
    Integer getNextOrderNum(Long periodId);

    /**
     * 检查顺序号是否唯一
     * 用于新增和修改时的顺序号唯一性校验
     *
     * @param periodId 时段定义ID
     * @param orderNum 顺序号
     * @param excludeSlotId 排除的时段信息ID（修改时排除自身）
     * @return 是否唯一
     */
    boolean isOrderNumUnique(Long periodId, Integer orderNum, Long excludeSlotId);

    /**
     * 验证时段信息
     * 校验时段信息的合法性（跨天逻辑等）
     *
     * @param bo 时段信息业务对象
     */
    void validateTimeSlot(InspectionTimeSlotBo bo);

    /**
     * 判断是否为跨天时段
     * 根据开始时间和结束时间判断
     *
     * @param startTime 开始时间（HH:mm）
     * @param endTime 结束时间（HH:mm）
     * @return 是否跨天
     */
    boolean isCrossDaySlot(String startTime, String endTime);

    /**
     * 判断是否为不跨天时段
     * 根据开始时间和结束时间判断
     *
     * @param startTime 开始时间（HH:mm）
     * @param endTime 结束时间（HH:mm）
     * @return 是否不跨天
     */
    boolean isNotCrossDaySlot(String startTime, String endTime);

    /**
     * 校验跨天时段
     * 跨天时段：endTime <= startTime
     *
     * @param startTime 开始时间（HH:mm）
     * @param endTime 结束时间（HH:mm）
     * @return 校验结果
     */
    boolean validateCrossDaySlot(String startTime, String endTime);

    /**
     * 校验不跨天时段
     * 不跨天时段：endTime > startTime
     *
     * @param startTime 开始时间（HH:mm）
     * @param endTime 结束时间（HH:mm）
     * @return 校验结果
     */
    boolean validateNotCrossDaySlot(String startTime, String endTime);

    /**
     * 统计时段信息数量（按时段定义）
     *
     * @param periodId 时段定义ID
     * @return 时段信息数量
     */
    long countSlotsByPeriodId(Long periodId);

    /**
     * 统计跨天时段数量（按时段定义）
     *
     * @param periodId 时段定义ID
     * @return 跨天时段数量
     */
    int countCrossDaySlots(Long periodId);

    /**
     * 统计非跨天时段数量（按时段定义）
     *
     * @param periodId 时段定义ID
     * @return 非跨天时段数量
     */
    int countNonCrossDaySlots(Long periodId);

    /**
     * 删除指定时段定义下的所有时段信息
     * 用于级联删除
     *
     * @param periodId 时段定义ID
     */
    void deleteByPeriodId(Long periodId);

    /**
     * 转换VO对象
     * 将实体对象转换为视图对象
     *
     * @param slot 时段信息实体
     * @return 时段信息视图对象
     */
    InspectionTimeSlotVo convertToVo(InspectionTimeSlot slot);

    /**
     * 转换VO列表
     * 将实体列表转换为视图对象列表
     *
     * @param slots 时段信息实体列表
     * @return 时段信息视图对象列表
     */
    List<InspectionTimeSlotVo> convertToVoList(List<InspectionTimeSlot> slots);

    /**
     * 转换BO对象
     * 将业务对象转换为实体对象
     *
     * @param bo 时段信息业务对象
     * @return 时段信息实体
     */
    InspectionTimeSlot convertToEntity(InspectionTimeSlotBo bo);

    /**
     * 转换预览VO对象
     * 将预览数据转换为视图对象
     *
     * @param orderNum 顺序号
     * @param startDateTime 开始日期时间
     * @param endDateTime 结束日期时间
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param isCrossDay 是否跨天
     * @return 预览视图对象
     */
    TimeSlotPreviewVo convertToPreviewVo(Integer orderNum, String startDateTime, String endDateTime,
                                       String startTime, String endTime, Integer isCrossDay);

    /**
     * 获取当前租户ID
     *
     * @return 当前租户ID
     */
    Long getCurrentTenantId();

    /**
     * 获取当前用户ID
     *
     * @return 当前用户ID
     */
    Long getCurrentUserId();
}