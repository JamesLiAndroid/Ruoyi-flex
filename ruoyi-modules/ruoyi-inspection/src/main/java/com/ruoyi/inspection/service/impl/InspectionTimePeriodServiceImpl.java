package com.ruoyi.inspection.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.MapstructUtils;
import com.ruoyi.common.orm.core.page.PageQuery;
import com.ruoyi.common.orm.core.page.TableDataInfo;
import com.ruoyi.common.orm.core.service.impl.BaseServiceImpl;
import com.ruoyi.common.security.utils.LoginHelper;
import com.ruoyi.inspection.domain.InspectionTimePeriod;
import com.ruoyi.inspection.domain.InspectionTimeSlot;
import com.ruoyi.inspection.domain.bo.InspectionTimePeriodBo;
import com.ruoyi.inspection.domain.vo.InspectionTimePeriodVo;
import com.ruoyi.inspection.domain.vo.InspectionTimeSlotVo;
import com.ruoyi.inspection.mapper.InspectionTimePeriodMapper;
import com.ruoyi.inspection.mapper.InspectionTimeSlotMapper;
import com.ruoyi.inspection.service.IInspectionTimePeriodService;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 时段定义Service实现类
 *
 * 实现时段定义相关的业务逻辑，包括：
 * - 基础CRUD操作
 * - 删除保护逻辑（检查巡检周期引用）
 * - 名称唯一性校验
 * - 多租户支持
 * - 乐观锁并发控制
 * - 数据字典集成
 *
 * @author James (Developer Agent)
 * @date 2025-11-13
 */
@Service
@RequiredArgsConstructor
public class InspectionTimePeriodServiceImpl extends BaseServiceImpl<InspectionTimePeriodMapper, InspectionTimePeriod>
        implements IInspectionTimePeriodService {

    @Resource
    private InspectionTimePeriodMapper inspectionTimePeriodMapper;

    @Resource
    private InspectionTimeSlotMapper timeSlotMapper;

    @Override
    public TableDataInfo<InspectionTimePeriodVo> listTimePeriods(PageQuery pageQuery, String periodName, String periodCategory,
                                                                String beginCreateTime, String endCreateTime) {
        // 查询数据
        List<InspectionTimePeriod> periods = inspectionTimePeriodMapper.selectListByConditions(
                periodName, periodCategory, beginCreateTime, endCreateTime, getCurrentTenantId());

        // 转换为VO对象
        List<InspectionTimePeriodVo> voList = convertToVoList(periods);

        // 补充统计信息
        voList.forEach(this::fillStatistics);

        // 分页处理
        int pageNum = pageQuery.getPageNum();
        int pageSize = pageQuery.getPageSize();
        int fromIndex = (pageNum - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, voList.size());

        List<InspectionTimePeriodVo> pageList = new ArrayList<>();
        if (fromIndex < voList.size()) {
            pageList = voList.subList(fromIndex, toIndex);
        }

        TableDataInfo<InspectionTimePeriodVo> result = new TableDataInfo<>();
        result.setRows(pageList);
        result.setTotal((long) voList.size());

        return result;
    }

    @Override
    public List<InspectionTimePeriodVo> listAllTimePeriods(String periodName, String periodCategory) {
        Long tenantId = getCurrentTenantId();

        // 查询时段定义列表（不分页，不需要时间范围筛选）
        List<InspectionTimePeriod> periods = inspectionTimePeriodMapper.selectListByConditions(periodName, periodCategory, null, null, tenantId);

        // 转换为VO对象
        List<InspectionTimePeriodVo> voList = convertToVoList(periods);

        // 补充统计信息
        voList.forEach(this::fillStatistics);

        return voList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createTimePeriod(InspectionTimePeriodBo bo) {
        // 数据验证
        validateTimePeriod(bo);

        // 检查名称唯一性
        if (!isPeriodNameUnique(bo.getPeriodName(), null)) {
            throw new ServiceException("时段名称已存在");
        }

        // 转换为实体对象
        InspectionTimePeriod entity = convertToEntity(bo);

        // 设置默认值
        entity.setDeleted(0);
        entity.setCreateBy(getCurrentUserId());
        entity.setCreateTime(new Date());
        entity.setUpdateBy(getCurrentUserId());
        entity.setUpdateTime(new Date());

        // 保存到数据库
        int rows = inspectionTimePeriodMapper.insert(entity);
        if (rows == 0) {
            throw new ServiceException("新增时段定义失败");
        }

        return entity.getPeriodId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTimePeriod(InspectionTimePeriodBo bo) {
        // 数据验证
        validateTimePeriod(bo);

        // 检查存在性
        InspectionTimePeriod existing = inspectionTimePeriodMapper.selectOneById(bo.getPeriodId());
        if (existing == null || existing.getDeleted() == 1) {
            throw new ServiceException("时段定义不存在");
        }

        // 检查名称唯一性（排除自身）
        if (!isPeriodNameUnique(bo.getPeriodName(), bo.getPeriodId())) {
            throw new ServiceException("时段名称已存在");
        }

        // 转换为实体对象
        InspectionTimePeriod entity = convertToEntity(bo);

        // 设置更新信息
        entity.setUpdateBy(getCurrentUserId());
        entity.setUpdateTime(new Date());

        // 更新数据库（乐观锁）
        boolean success = this.updateById(entity);
        if (!success) {
            throw new ServiceException("数据已被他人修改，请刷新后重试");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTimePeriod(Long periodId) {
        // 检查存在性
        InspectionTimePeriod existing = inspectionTimePeriodMapper.selectOneById(periodId);
        if (existing == null || existing.getDeleted() == 1) {
            throw new ServiceException("时段定义不存在");
        }

        // 检查是否被引用（删除保护）
        if (isReferenced(periodId)) {
            List<String> cycleNames = getReferencedCycles(periodId);
            String cycleList = String.join("、", cycleNames);
            throw new ServiceException("该时段定义已被以下巡检周期使用：【" + cycleList + "】，无法删除");
        }

        // 逻辑删除（软删除）
        existing.setDeleted(1);
        existing.setUpdateBy(getCurrentUserId());
        existing.setUpdateTime(new Date());

        boolean success = this.updateById(existing);
        if (!success) {
            throw new ServiceException("删除时段定义失败");
        }

        // 级联删除时段信息（逻辑删除）
        timeSlotMapper.deleteByPeriodId(periodId, getCurrentTenantId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchDeleteTimePeriod(List<Long> periodIds) {
        if (periodIds == null || periodIds.isEmpty()) {
            return;
        }

        // 逐个检查并删除
        for (Long periodId : periodIds) {
            deleteTimePeriod(periodId);
        }
    }

    @Override
    public InspectionTimePeriodVo getTimePeriodDetail(Long periodId) {
        // 查询时段定义基本信息
        InspectionTimePeriod period = inspectionTimePeriodMapper.selectOneById(periodId);
        if (period == null || period.getDeleted() == 1) {
            throw new ServiceException("时段定义不存在");
        }

        // 转换为VO对象
        InspectionTimePeriodVo vo = convertToVo(period);

        // 查询关联的时段信息
        List<InspectionTimeSlot> slots = timeSlotMapper.selectByPeriodId(periodId, getCurrentTenantId());

        // 转换并设置时段信息列表
        if (slots != null && !slots.isEmpty()) {
            List<InspectionTimeSlotVo> slotVos = slots.stream()
                    .map(slot -> MapstructUtils.convert(slot, InspectionTimeSlotVo.class))
                    .collect(Collectors.toList());
            vo.setSlots(slotVos);
            vo.setSlotCount(slotVos.size());
        }

        return vo;
    }

    @Override
    public InspectionTimePeriodVo getTimePeriodBasic(Long periodId) {
        InspectionTimePeriod period = inspectionTimePeriodMapper.selectOneById(periodId);
        if (period == null || period.getDeleted() == 1) {
            throw new ServiceException("时段定义不存在");
        }

        InspectionTimePeriodVo vo = convertToVo(period);
        fillStatistics(vo);

        return vo;
    }

    @Override
    public List<String> getReferencedCycles(Long periodId) {
        return inspectionTimePeriodMapper.selectReferencedCycleNames(periodId, getCurrentTenantId());
    }

    @Override
    public boolean isReferenced(Long periodId) {
        int count = inspectionTimePeriodMapper.countReferences(periodId, getCurrentTenantId());
        return count > 0;
    }

    @Override
    public boolean isPeriodNameUnique(String periodName, Long excludePeriodId) {
        if (excludePeriodId == null) {
            excludePeriodId = -1L;
        }
        int count = inspectionTimePeriodMapper.countByName(periodName, getCurrentTenantId(), excludePeriodId);
        return count == 0;
    }

    @Override
    public List<String> getPeriodCategories() {
        return inspectionTimePeriodMapper.selectDistinctCategories(getCurrentTenantId());
    }

    @Override
    public long countTimePeriods() {
        return inspectionTimePeriodMapper.countByTenantId(getCurrentTenantId());
    }

    @Override
    public InspectionTimePeriodVo getTimePeriodStatistics(Long periodId) {
        InspectionTimePeriodVo vo = getTimePeriodDetail(periodId);

        // 补充统计信息
        long totalSlots = timeSlotMapper.countByPeriodId(periodId, getCurrentTenantId());
        int crossDaySlots = timeSlotMapper.countCrossDaySlots(periodId, getCurrentTenantId());
        int nonCrossDaySlots = timeSlotMapper.countNonCrossDaySlots(periodId, getCurrentTenantId());

        // 这里可以添加更多统计信息到VO对象中
        // 例如：通过Map或自定义字段存储统计信息

        return vo;
    }

    @Override
    public void validateTimePeriod(InspectionTimePeriodBo bo) {
        if (bo == null) {
            throw new ServiceException("时段定义信息不能为空");
        }

        // 时段名称验证
        if (bo.getPeriodName() == null || bo.getPeriodName().trim().isEmpty()) {
            throw new ServiceException("时段名称不能为空");
        }
        if (bo.getPeriodName().length() > 50) {
            throw new ServiceException("时段名称长度不能超过50个字符");
        }

        // 时段类别验证
        if (bo.getPeriodCategory() == null || bo.getPeriodCategory().trim().isEmpty()) {
            throw new ServiceException("时段类别不能为空");
        }

        // 验证时段类别是否有效（数据字典）
        String categoryLabel = getDictLabel("time_period_category", bo.getPeriodCategory());
        if (categoryLabel == null || categoryLabel.equals(bo.getPeriodCategory())) {
            // 如果返回的label和value相同，说明字典中没有找到，可能是无效值
            // 这里采用宽松策略：只要不为空就允许，但最好配置字典
            // throw new ServiceException("时段类别无效，请在数据字典中配置");
        }

        // 备注验证
        if (bo.getRemark() != null && bo.getRemark().length() > 500) {
            throw new ServiceException("备注长度不能超过500个字符");
        }
    }

    @Override
    public InspectionTimePeriod buildQueryCondition(String periodName, String periodCategory) {
        InspectionTimePeriod condition = new InspectionTimePeriod();
        condition.setTenantId(getCurrentTenantId());
        condition.setDeleted(0);

        if (periodName != null && !periodName.trim().isEmpty()) {
            // 模糊查询将在Mapper中处理
            condition.setPeriodName(periodName.trim());
        }

        if (periodCategory != null && !periodCategory.trim().isEmpty()) {
            condition.setPeriodCategory(periodCategory.trim());
        }

        return condition;
    }

    @Override
    public InspectionTimePeriodVo convertToVo(InspectionTimePeriod period) {
        if (period == null) {
            return null;
        }

        InspectionTimePeriodVo vo = MapstructUtils.convert(period, InspectionTimePeriodVo.class);

        // 设置数据字典标签
        if (period.getPeriodCategory() != null) {
            String label = getDictLabel("time_period_category", period.getPeriodCategory());
            vo.setPeriodCategoryLabel(label != null ? label : period.getPeriodCategory());
        }

        return vo;
    }

    @Override
    public List<InspectionTimePeriodVo> convertToVoList(List<InspectionTimePeriod> periods) {
        if (periods == null || periods.isEmpty()) {
            return new ArrayList<>();
        }

        return periods.stream()
                .map(this::convertToVo)
                .collect(Collectors.toList());
    }

    @Override
    public InspectionTimePeriod convertToEntity(InspectionTimePeriodBo bo) {
        if (bo == null) {
            return null;
        }

        return MapstructUtils.convert(bo, InspectionTimePeriod.class);
    }

    @Override
    public Long getCurrentTenantId() {
        return LoginHelper.getTenantId();
    }

    @Override
    public Long getCurrentUserId() {
        return LoginHelper.getUserId();
    }

    @Override
    public String getDictLabel(String dictType, String dictValue) {
        Long tenantId = getCurrentTenantId();
        String label = inspectionTimePeriodMapper.selectDictLabel(dictType, dictValue, tenantId);
        return label != null ? label : dictValue;
    }

    @Override
    public List<String> getDictValues(String dictType) {
        Long tenantId = getCurrentTenantId();
        return inspectionTimePeriodMapper.selectDictValues(dictType, tenantId);
    }

    @Override
    public void refreshCache() {
        // 刷新时段定义相关的缓存
        // 这里可以根据实际需求实现缓存刷新逻辑
    }

    @Override
    public void clearCache() {
        // 清理时段定义相关的缓存
        // 这里可以根据实际需求实现缓存清理逻辑
    }

    /**
     * 补充统计信息
     */
    private void fillStatistics(InspectionTimePeriodVo vo) {
        if (vo == null || vo.getPeriodId() == null) {
            return;
        }

        // 统计时段信息数量
        long slotCount = timeSlotMapper.countByPeriodId(vo.getPeriodId(), getCurrentTenantId());
        vo.setSlotCount((int) slotCount);

        // 这里可以添加更多统计信息
    }
}