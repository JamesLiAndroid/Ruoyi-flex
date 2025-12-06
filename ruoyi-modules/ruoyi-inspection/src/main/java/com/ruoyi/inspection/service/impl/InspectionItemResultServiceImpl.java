package com.ruoyi.inspection.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.MapstructUtils;
import com.ruoyi.common.orm.core.service.impl.BaseServiceImpl;
import com.ruoyi.inspection.domain.InspectionItemResult;
import com.ruoyi.inspection.domain.InspectionRecord;
import com.ruoyi.inspection.domain.bo.InspectionItemResultBo;
import com.ruoyi.inspection.domain.vo.InspectionItemResultVo;
import com.ruoyi.inspection.mapper.InspectionItemResultMapper;
import com.ruoyi.inspection.mapper.InspectionRecordMapper;
import com.ruoyi.inspection.service.IInspectionItemResultService;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 巡查项目结果Service实现类
 *
 * @author James (Developer Agent)
 * @date 2025-11-26
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class InspectionItemResultServiceImpl extends BaseServiceImpl<InspectionItemResultMapper, InspectionItemResult> implements IInspectionItemResultService {

    @Resource
    private InspectionItemResultMapper inspectionItemResultMapper;

    @Resource
    private InspectionRecordMapper inspectionRecordMapper;

    /**
     * 批量保存巡查项目结果
     *
     * @param recordId 记录ID
     * @param boList   巡查项目结果列表
     * @return 保存成功返回true
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchSaveResults(Long recordId, List<InspectionItemResultBo> boList) {
        // 1. 校验记录是否存在
        InspectionRecord record = inspectionRecordMapper.selectOneById(recordId);
        if (ObjectUtil.isNull(record)) {
            throw new ServiceException("巡检记录不存在");
        }

        // 2. 校验输入参数
        if (ObjectUtil.isEmpty(boList)) {
            throw new ServiceException("巡查项目结果列表不能为空");
        }

        // 3. 转换为实体列表
        List<InspectionItemResult> resultList = new ArrayList<>();
        for (InspectionItemResultBo bo : boList) {
            // 校验必填字段
            if (ObjectUtil.isNull(bo.getItemId())) {
                throw new ServiceException("项目ID不能为空");
            }
            if (StrUtil.isBlank(bo.getActualValue())) {
                throw new ServiceException("填写值不能为空");
            }

            // 设置记录ID
            bo.setRecordId(recordId);

            // 转换为实体
            InspectionItemResult result = MapstructUtils.convert(bo, InspectionItemResult.class);

            // 设置默认值
            if (StrUtil.isBlank(result.getSyncStatus())) {
                result.setSyncStatus("PENDING"); // 默认待同步状态
            }
            if (ObjectUtil.isNull(result.getIsAbnormal())) {
                result.setIsAbnormal(0); // 默认不异常
            }

            resultList.add(result);
        }

        // 4. 批量保存（每批500条）
        return this.saveBatch(resultList, 500);
    }

    /**
     * 保存单个巡查项目结果
     *
     * @param bo 巡查项目结果业务对象
     * @return 保存成功的结果ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long saveResult(InspectionItemResultBo bo) {
        // 1. 校验记录是否存在
        InspectionRecord record = inspectionRecordMapper.selectOneById(bo.getRecordId());
        if (ObjectUtil.isNull(record)) {
            throw new ServiceException("巡检记录不存在");
        }

        // 2. 校验必填字段
        if (ObjectUtil.isNull(bo.getItemId())) {
            throw new ServiceException("项目ID不能为空");
        }
        if (StrUtil.isBlank(bo.getActualValue())) {
            throw new ServiceException("填写值不能为空");
        }

        // 3. 转换为实体
        InspectionItemResult result = MapstructUtils.convert(bo, InspectionItemResult.class);

        // 4. 设置默认值
        if (StrUtil.isBlank(result.getSyncStatus())) {
            result.setSyncStatus("PENDING");
        }
        if (ObjectUtil.isNull(result.getIsAbnormal())) {
            result.setIsAbnormal(0);
        }

        // 5. 保存（BaseEntity会自动填充tenant_id、version、create_time、create_by等字段）
        this.save(result);

        return result.getResultId();
    }

    /**
     * 根据记录ID查询所有巡查项目结果
     *
     * @param recordId 记录ID
     * @return 巡查项目结果列表
     */
    @Override
    public List<InspectionItemResultVo> listByRecordId(Long recordId) {
        List<InspectionItemResult> resultList = inspectionItemResultMapper.selectByRecordId(recordId);
        return MapstructUtils.convert(resultList, InspectionItemResultVo.class);
    }

    /**
     * 查询巡查项目结果的最大更新时间
     *
     * @return 最大更新时间
     */
    @Override
    public LocalDateTime getMaxUpdateTime() {
        return inspectionItemResultMapper.selectMaxUpdateTime();
    }

    /**
     * 统计记录下的巡查项目结果数量
     *
     * @param recordId 记录ID
     * @return 结果数量
     */
    @Override
    public int countByRecordId(Long recordId) {
        return inspectionItemResultMapper.countByRecordId(recordId);
    }

    /**
     * 删除记录下的所有巡查项目结果
     *
     * @param recordId 记录ID
     * @return 删除数量
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteByRecordId(Long recordId) {
        return inspectionItemResultMapper.deleteByRecordId(recordId);
    }

    /**
     * 批量查询巡查项目结果
     *
     * @param lastSyncTime 上次同步时间
     * @return 巡查项目结果列表
     */
    @Override
    public List<InspectionItemResultVo> listByLastSyncTime(LocalDateTime lastSyncTime) {
        QueryWrapper queryWrapper = QueryWrapper.create();

        if (ObjectUtil.isNotNull(lastSyncTime)) {
            queryWrapper.where("update_time > {0}", lastSyncTime);
        }

        queryWrapper.orderBy("update_time ASC");

        return this.listAs(queryWrapper, InspectionItemResultVo.class);
    }
}
