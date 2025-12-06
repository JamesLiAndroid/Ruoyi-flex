package com.ruoyi.inspection.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.MapstructUtils;
import com.ruoyi.common.orm.core.service.impl.BaseServiceImpl;
import com.ruoyi.inspection.domain.InspectionPoint;
import com.ruoyi.inspection.domain.InspectionRecord;
import com.ruoyi.inspection.domain.InspectionTask;
import com.ruoyi.inspection.domain.bo.InspectionRecordBo;
import com.ruoyi.inspection.domain.vo.InspectionRecordVo;
import com.ruoyi.inspection.mapper.InspectionPointMapper;
import com.ruoyi.inspection.mapper.InspectionRecordMapper;
import com.ruoyi.inspection.mapper.InspectionRoutePointMapper;
import com.ruoyi.inspection.mapper.InspectionTaskMapper;
import com.ruoyi.inspection.service.IInspectionRecordService;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 巡检记录Service实现类
 *
 * @author James (Developer Agent)
 * @date 2025-11-26
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class InspectionRecordServiceImpl extends BaseServiceImpl<InspectionRecordMapper, InspectionRecord> implements IInspectionRecordService {

    @Resource
    private InspectionRecordMapper inspectionRecordMapper;

    @Resource
    private InspectionPointMapper inspectionPointMapper;

    @Resource
    private InspectionTaskMapper inspectionTaskMapper;

    @Resource
    private InspectionRoutePointMapper inspectionRoutePointMapper;

    /**
     * 保存巡检记录
     *
     * @param bo 巡检记录业务对象
     * @return 保存成功的记录ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long saveRecord(InspectionRecordBo bo) {
        // 1. 校验点位是否存在
        InspectionPoint point = inspectionPointMapper.selectOneById(bo.getPointId());
        if (ObjectUtil.isNull(point)) {
            throw new ServiceException("巡检点位不存在");
        }

        // 2. 校验是否需要强制拍照（从路线-点位关联表获取配置）
        InspectionTask task = inspectionTaskMapper.selectOneById(bo.getTaskId());
        if (ObjectUtil.isNull(task)) {
            throw new ServiceException("巡检任务不存在");
        }

        Boolean isPhotoRequired = inspectionRoutePointMapper.selectIsPhotoRequired(task.getRouteId(), bo.getPointId());
        if (Boolean.TRUE.equals(isPhotoRequired)) {
            if (ObjectUtil.isNull(bo.getPhotoCount()) || bo.getPhotoCount() == 0) {
                throw new ServiceException("该点位在当前路线中需要强制拍照，请至少上传一张照片");
            }
        }

        // 3. 校验验证方式
        if (StrUtil.isBlank(bo.getVerificationMethod())) {
            throw new ServiceException("验证方式不能为空");
        }

        // 校验NFC验证方式
        if ("NFC".equals(bo.getVerificationMethod())) {
            if (StrUtil.isBlank(bo.getNfcUid())) {
                throw new ServiceException("NFC验证方式需要提供卡UID");
            }
            // 校验NFC卡UID是否与点位匹配
            if (!bo.getNfcUid().equalsIgnoreCase(point.getCardId())) {
                throw new ServiceException("NFC卡UID与点位配置不匹配");
            }
        }

        // 校验二维码验证方式
        if ("QRCODE".equals(bo.getVerificationMethod())) {
            if (StrUtil.isBlank(bo.getQrcodeContent())) {
                throw new ServiceException("二维码验证方式需要提供二维码内容");
            }
        }

        // 4. 检查是否已存在记录（任务+点位唯一）
        InspectionRecord existRecord = inspectionRecordMapper.selectByTaskAndPoint(bo.getTaskId(), bo.getPointId());
        if (ObjectUtil.isNotNull(existRecord)) {
            // 如果已存在记录，则更新
            InspectionRecord updateRecord = MapstructUtils.convert(bo, InspectionRecord.class);
            updateRecord.setRecordId(existRecord.getRecordId());
            updateRecord.setVersion(existRecord.getVersion());
            boolean updated = this.updateById(updateRecord);
            if (!updated) {
                throw new ServiceException("数据已被他人修改，请刷新后重试");
            }
            return existRecord.getRecordId();
        }

        // 5. 转换为实体并保存
        InspectionRecord record = MapstructUtils.convert(bo, InspectionRecord.class);

        // 6. 设置初始状态
        if (StrUtil.isBlank(record.getSyncStatus())) {
            record.setSyncStatus("PENDING"); // 默认待同步状态
        }
        if (ObjectUtil.isNull(record.getInspectionTime())) {
            record.setInspectionTime(LocalDateTime.now());
        }

        // 7. 保存（BaseEntity会自动填充tenant_id、version、create_time、create_by等字段）
        this.save(record);

        return record.getRecordId();
    }

    /**
     * 根据任务ID和点位ID查询巡检记录
     *
     * @param taskId  任务ID
     * @param pointId 点位ID
     * @return 巡检记录详情
     */
    @Override
    public InspectionRecordVo getByTaskAndPoint(Long taskId, Long pointId) {
        InspectionRecord record = inspectionRecordMapper.selectByTaskAndPoint(taskId, pointId);
        if (ObjectUtil.isNull(record)) {
            return null;
        }
        return MapstructUtils.convert(record, InspectionRecordVo.class);
    }

    /**
     * 根据记录ID查询巡检记录详情
     *
     * @param recordId 记录ID
     * @return 巡检记录详情
     */
    @Override
    public InspectionRecordVo getRecordDetail(Long recordId) {
        InspectionRecord record = this.getById(recordId);
        if (ObjectUtil.isNull(record)) {
            throw new ServiceException("巡检记录不存在");
        }
        return MapstructUtils.convert(record, InspectionRecordVo.class);
    }

    /**
     * 查询巡检记录的最大更新时间
     *
     * @return 最大更新时间
     */
    @Override
    public LocalDateTime getMaxUpdateTime() {
        return inspectionRecordMapper.selectMaxUpdateTime();
    }

    /**
     * 完成巡检记录
     *
     * @param recordId 记录ID
     * @return 更新成功返回true
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean completeRecord(Long recordId) {
        // 1. 检查记录是否存在
        InspectionRecord record = this.getById(recordId);
        if (ObjectUtil.isNull(record)) {
            throw new ServiceException("巡检记录不存在");
        }

        // 2. 更新同步状态
        record.setSyncStatus("SYNCED");
        record.setSyncTime(LocalDateTime.now());

        // 3. 保存（使用乐观锁）
        boolean updated = this.updateById(record);
        if (!updated) {
            throw new ServiceException("数据已被他人修改，请刷新后重试");
        }

        return true;
    }

    /**
     * 统计任务下的巡检记录数量
     *
     * @param taskId 任务ID
     * @return 记录数量
     */
    @Override
    public int countByTaskId(Long taskId) {
        return inspectionRecordMapper.countByTaskId(taskId);
    }

    /**
     * 批量查询巡检记录
     *
     * @param lastSyncTime 上次同步时间
     * @return 巡检记录列表
     */
    @Override
    public List<InspectionRecordVo> listByLastSyncTime(LocalDateTime lastSyncTime) {
        QueryWrapper queryWrapper = QueryWrapper.create();

        if (ObjectUtil.isNotNull(lastSyncTime)) {
            queryWrapper.where("update_time > {0}", lastSyncTime);
        }

        queryWrapper.orderBy("update_time ASC");

        return this.listAs(queryWrapper, InspectionRecordVo.class);
    }

    /**
     * 跳检点位
     *
     * @param recordId   记录ID
     * @param pointId    点位ID
     * @param skipReason 跳检原因
     * @param skipRemark 跳检备注
     * @return 保存成功返回true
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean skipPoint(Long recordId, Long pointId, String skipReason, String skipRemark) {
        // 1. 验证跳检原因
        if (StrUtil.isBlank(skipReason)) {
            throw new ServiceException("跳检原因不能为空");
        }

        // 2. 验证跳检原因长度
        if (skipReason.length() > 500) {
            throw new ServiceException("跳检原因长度不能超过500个字符");
        }

        // 3. 验证跳检备注长度
        if (StrUtil.isNotBlank(skipRemark) && skipRemark.length() > 1000) {
            throw new ServiceException("跳检备注长度不能超过1000个字符");
        }

        // 4. 检查记录是否存在
        InspectionRecord record = this.getById(recordId);
        if (ObjectUtil.isNull(record)) {
            throw new ServiceException("巡检记录不存在");
        }

        // 5. 检查是否已完成（已完成的不能跳检）
        if ("COMPLETED".equals(record.getStatus())) {
            throw new ServiceException("该点位已完成巡检，不能跳检");
        }

        // 6. 更新记录为跳检状态
        record.setStatus("SKIPPED");
        record.setSkipReason(skipReason);
        record.setSkipRemark(skipRemark);
        record.setSkipTime(LocalDateTime.now());
        record.setPointId(pointId);

        // 7. 清空验证方式相关字段（因为未读卡）
        record.setVerificationMethod(null);
        record.setNfcUid(null);
        record.setQrcodeContent(null);

        // 8. 保存（使用乐观锁）
        boolean updated = this.updateById(record);
        if (!updated) {
            throw new ServiceException("数据已被他人修改，请刷新后重试");
        }

        return true;
    }

    /**
     * 清除跳检记录（用于重新巡检）
     *
     * @param recordId 记录ID
     * @return 清除成功返回true
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean clearSkipRecord(Long recordId) {
        // 1. 检查记录是否存在
        InspectionRecord record = this.getById(recordId);
        if (ObjectUtil.isNull(record)) {
            throw new ServiceException("巡检记录不存在");
        }

        // 2. 检查是否为跳检状态
        if (!"SKIPPED".equals(record.getStatus())) {
            throw new ServiceException("该记录不是跳检状态，无法清除");
        }

        // 3. 清除跳检相关字段，重置为待巡检状态
        record.setStatus("PENDING");
        record.setSkipReason(null);
        record.setSkipRemark(null);
        record.setSkipTime(null);

        // 4. 保存（使用乐观锁）
        boolean updated = this.updateById(record);
        if (!updated) {
            throw new ServiceException("数据已被他人修改，请刷新后重试");
        }

        return true;
    }

    /**
     * 获取跳检统计信息
     *
     * @param taskId 任务ID
     * @return 跳检统计信息
     */
    @Override
    public Map<String, Object> getSkipStatistics(Long taskId) {
        // 构建查询条件
        QueryWrapper queryWrapper = QueryWrapper.create()
            .where("task_id = {0}", taskId)
            .and("status = {0}", "SKIPPED");

        // 统计跳检记录数
        long totalSkipped = this.count(queryWrapper);

        // 统计不同点位数（去重）
        QueryWrapper distinctWrapper = QueryWrapper.create()
            .select("COUNT(DISTINCT point_id) as unique_points")
            .from("inspection_record")
            .where("task_id = {0}", taskId)
            .and("status = {0}", "SKIPPED");

        List<InspectionRecord> distinctResult = this.list(distinctWrapper);
        long uniquePoints = distinctResult.size();

        // 构造返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("totalSkipped", totalSkipped);
        result.put("uniquePoints", uniquePoints);
        result.put("taskId", taskId);

        return result;
    }
}
