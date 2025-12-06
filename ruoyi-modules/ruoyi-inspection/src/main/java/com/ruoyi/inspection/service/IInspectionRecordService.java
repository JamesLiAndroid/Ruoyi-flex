package com.ruoyi.inspection.service;

import com.ruoyi.common.orm.core.service.IBaseService;
import com.ruoyi.inspection.domain.InspectionRecord;
import com.ruoyi.inspection.domain.bo.InspectionRecordBo;
import com.ruoyi.inspection.domain.vo.InspectionRecordVo;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 巡检记录Service接口
 *
 * @author James (Developer Agent)
 * @date 2025-11-26
 */
public interface IInspectionRecordService extends IBaseService<InspectionRecord> {

    /**
     * 保存巡检记录
     * <p>执行以下校验：
     * <ul>
     *   <li>校验任务是否存在</li>
     *   <li>校验点位是否存在</li>
     *   <li>校验点位是否需要强制拍照</li>
     *   <li>校验验证方式与点位配置是否匹配</li>
     *   <li>检查是否已存在记录（任务+点位唯一）</li>
     * </ul>
     *
     * @param bo 巡检记录业务对象
     * @return 保存成功的记录ID
     */
    Long saveRecord(InspectionRecordBo bo);

    /**
     * 根据任务ID和点位ID查询巡检记录
     *
     * @param taskId  任务ID
     * @param pointId 点位ID
     * @return 巡检记录详情
     */
    InspectionRecordVo getByTaskAndPoint(Long taskId, Long pointId);

    /**
     * 根据记录ID查询巡检记录详情
     *
     * @param recordId 记录ID
     * @return 巡检记录详情
     */
    InspectionRecordVo getRecordDetail(Long recordId);

    /**
     * 查询巡检记录的最大更新时间
     * <p>用于移动端数据同步
     *
     * @return 最大更新时间
     */
    LocalDateTime getMaxUpdateTime();

    /**
     * 完成巡检记录
     * <p>更新记录状态和同步状态
     *
     * @param recordId 记录ID
     * @return 更新成功返回true
     */
    boolean completeRecord(Long recordId);

    /**
     * 统计任务下的巡检记录数量
     *
     * @param taskId 任务ID
     * @return 记录数量
     */
    int countByTaskId(Long taskId);

    /**
     * 批量查询巡检记录
     * <p>用于移动端数据同步
     *
     * @param lastSyncTime 上次同步时间
     * @return 巡检记录列表
     */
    List<InspectionRecordVo> listByLastSyncTime(LocalDateTime lastSyncTime);

    /**
     * 跳检点位
     * <p>执行以下操作：
     * <ul>
     *   <li>验证跳检原因是否填写</li>
     *   <li>验证跳检原因和备注长度</li>
     *   <li>保存跳检记录（status=SKIPPED）</li>
     *   <li>记录跳检时间</li>
     * </ul>
     *
     * @param recordId   记录ID
     * @param pointId    点位ID
     * @param skipReason 跳检原因
     * @param skipRemark 跳检备注（可选）
     * @return 保存成功返回true
     */
    boolean skipPoint(Long recordId, Long pointId, String skipReason, String skipRemark);

    /**
     * 清除跳检记录（用于重新巡检）
     * <p>将跳检状态重置为待巡检状态
     *
     * @param recordId 记录ID
     * @return 清除成功返回true
     */
    boolean clearSkipRecord(Long recordId);

    /**
     * 获取跳检统计信息
     * <p>统计任务下的跳检点位数量
     *
     * @param taskId 任务ID
     * @return 跳检统计信息（包含总跳检数、不同点位数等）
     */
    java.util.Map<String, Object> getSkipStatistics(Long taskId);
}
