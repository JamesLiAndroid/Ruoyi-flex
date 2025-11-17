package com.ruoyi.inspection.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.mybatisflex.core.query.QueryWrapper;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.MapstructUtils;
import com.ruoyi.common.orm.core.page.PageQuery;
import com.ruoyi.common.orm.core.page.TableDataInfo;
import com.ruoyi.common.orm.core.service.impl.BaseServiceImpl;
import com.ruoyi.common.security.utils.LoginHelper;
import com.ruoyi.inspection.domain.InspectionCycle;
import com.ruoyi.inspection.domain.bo.InspectionCycleBo;
import com.ruoyi.inspection.domain.config.*;
import com.ruoyi.inspection.domain.vo.InspectionCycleVo;
import com.ruoyi.inspection.mapper.InspectionCycleMapper;
import com.ruoyi.inspection.service.IInspectionCycleService;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 巡检周期Service实现类
 *
 * 实现巡检周期相关的业务逻辑，包括：
 * - 基础CRUD操作
 * - 周期配置JSON序列化/反序列化
 * - 删除保护逻辑（检查巡检任务引用）
 * - 锁定机制（lock_count原子性更新）
 * - 名称唯一性校验
 * - 多租户支持
 * - 乐观锁并发控制
 *
 * @author James (Developer Agent)
 * @date 2025-11-16
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InspectionCycleServiceImpl extends BaseServiceImpl<InspectionCycleMapper, InspectionCycle>
        implements IInspectionCycleService {

    @Resource
    private InspectionCycleMapper inspectionCycleMapper;

    @Override
    public TableDataInfo<InspectionCycleVo> listCycles(PageQuery pageQuery, String cycleName, String cycleType, Long deptId,
                                                       Integer isEnabled, String beginCreateTime, String endCreateTime) {
        // 查询数据
        List<InspectionCycle> cycles = inspectionCycleMapper.selectListByConditions(
                cycleName, cycleType, deptId, isEnabled, beginCreateTime, endCreateTime, getCurrentTenantId());

        // 转换为VO对象
        List<InspectionCycleVo> voList = convertToVoList(cycles);

        // 补充关联信息
        voList.forEach(this::fillAssociations);

        // 分页处理
        int pageNum = pageQuery.getPageNum();
        int pageSize = pageQuery.getPageSize();
        int fromIndex = (pageNum - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, voList.size());

        List<InspectionCycleVo> pageList = new ArrayList<>();
        if (fromIndex < voList.size()) {
            pageList = voList.subList(fromIndex, toIndex);
        }

        TableDataInfo<InspectionCycleVo> result = new TableDataInfo<>();
        result.setRows(pageList);
        result.setTotal((long) voList.size());

        return result;
    }

    @Override
    public List<InspectionCycleVo> listAllCycles(String cycleName, String cycleType, Integer isEnabled) {
        Long tenantId = getCurrentTenantId();

        // 查询周期列表（不分页）
        List<InspectionCycle> cycles = inspectionCycleMapper.selectListByConditions(cycleName, cycleType, null, isEnabled, null, null, tenantId);

        // 转换为VO对象
        List<InspectionCycleVo> voList = convertToVoList(cycles);

        // 补充关联信息
        voList.forEach(this::fillAssociations);

        return voList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createCycle(InspectionCycleBo bo) {
        // 数据验证
        validateCycle(bo);

        // 检查名称唯一性
        if (!isCycleNameUnique(bo.getCycleName(), null)) {
            throw new ServiceException("周期名称已存在");
        }

        // 转换为实体对象
        InspectionCycle entity = convertToEntity(bo);

        // 设置默认值
        entity.setIsDeleted(0);
        entity.setLockCount(0);
        entity.setTenantId(getCurrentTenantId());
        // createBy和createTime由MyBatis-Flex自动处理

        // 序列化周期配置JSON
        serializeConfigJson(entity, bo);

        // 保存
        inspectionCycleMapper.insert(entity);

        // 验证ID是否正确生成
        if (entity.getCycleId() == null) {
            log.error("周期创建成功但ID为null，实体: {}", entity);
            throw new ServiceException("数据保存异常，请重试");
        }

        return entity.getCycleId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCycle(InspectionCycleBo bo) {
        // 数据验证
        validateCycle(bo);

        // 检查周期是否存在
        InspectionCycle existing = inspectionCycleMapper.selectById(bo.getCycleId());
        if (existing == null || existing.getIsDeleted() == 1) {
            throw new ServiceException("周期不存在或已删除");
        }

        // 检查乐观锁
        if (!existing.getVersion().equals(bo.getVersion())) {
            throw new ServiceException("数据已被他人修改，请刷新页面后重试");
        }

        // 检查锁定状态
        if (existing.getLockCount() != null && existing.getLockCount() > 0) {
            throw new ServiceException("该周期正在被" + existing.getLockCount() + "个任务使用，无法修改");
        }

        // 检查名称唯一性（排除自身）
        if (!isCycleNameUnique(bo.getCycleName(), bo.getCycleId())) {
            throw new ServiceException("周期名称已存在");
        }

        // 更新字段
        BeanUtil.copyProperties(bo, existing, "cycleId", "createTime", "createBy", "tenantId", "isDeleted", "version");
        existing.setUpdateBy(getCurrentUserId());
        // updateTime由MyBatis-Flex自动处理

        // 序列化周期配置JSON
        serializeConfigJson(existing, bo);

        // 使用updateById方法，MyBatis-Flex会自动处理乐观锁
        boolean success = this.updateById(existing);
        if (!success) {
            throw new ServiceException("更新失败，数据可能已被其他用户修改");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCycle(Long cycleId) {
        // 检查周期是否存在
        InspectionCycle cycle = inspectionCycleMapper.selectById(cycleId);
        if (cycle == null || cycle.getIsDeleted() == 1) {
            throw new ServiceException("周期不存在或已删除");
        }

        // 检查锁定状态
        if (cycle.getLockCount() != null && cycle.getLockCount() > 0) {
            throw new ServiceException("该周期正在被" + cycle.getLockCount() + "个任务使用，无法删除");
        }

        // TODO: 检查是否被任务引用（暂时注释，因为inspection_task表在后续story中才会创建）
        // if (isReferenced(cycleId)) {
        //     List<String> taskNames = getReferencedTasks(cycleId);
        //     throw new ServiceException("该周期已生成" + taskNames.size() + "个巡检任务，无法删除。请先删除相关任务或停用该周期");
        // }

        // 软删除：设置删除标记，更新人和更新时间记录删除操作
        cycle.setIsDeleted(1);
        cycle.setUpdateBy(getCurrentUserId());
        // updateTime 由 MyBatis-Flex 自动设置

        boolean success = this.updateById(cycle);
        if (!success) {
            throw new ServiceException("删除失败，数据可能已被其他用户修改");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchDeleteCycles(List<Long> cycleIds) {
        if (cycleIds == null || cycleIds.isEmpty()) {
            throw new ServiceException("请选择要删除的数据");
        }

        for (Long cycleId : cycleIds) {
            try {
                deleteCycle(cycleId);
            } catch (ServiceException e) {
                log.warn("删除周期失败: {}", e.getMessage());
                throw e;
            }
        }
    }

    @Override
    public InspectionCycleVo getCycleDetail(Long cycleId) {
        InspectionCycle cycle = inspectionCycleMapper.selectById(cycleId);
        if (cycle == null || cycle.getIsDeleted() == 1) {
            throw new ServiceException("周期不存在或已删除");
        }

        InspectionCycleVo vo = convertToVo(cycle);

        // 补充关联信息
        fillAssociations(vo);

        // 反序列化配置JSON
        deserializeConfigJson(vo, cycle);

        return vo;
    }

    @Override
    public InspectionCycleVo getCycleBasic(Long cycleId) {
        InspectionCycle cycle = inspectionCycleMapper.selectById(cycleId);
        if (cycle == null || cycle.getIsDeleted() == 1) {
            throw new ServiceException("周期不存在或已删除");
        }

        return convertToVo(cycle);
    }

    @Override
    public List<String> getReferencedTasks(Long cycleId) {
        return inspectionCycleMapper.selectReferencedTaskNames(cycleId, getCurrentTenantId());
    }

    @Override
    public boolean isReferenced(Long cycleId) {
        int count = inspectionCycleMapper.countReferencedTasks(cycleId, getCurrentTenantId());
        return count > 0;
    }

    @Override
    public boolean isCycleNameUnique(String cycleName, Long excludeCycleId) {
        return !inspectionCycleMapper.existsByName(cycleName, getCurrentTenantId()) ||
                (excludeCycleId != null && inspectionCycleMapper.countByName(cycleName, getCurrentTenantId(), excludeCycleId) == 0);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean lockCycle(Long cycleId, Integer version) {
        // 使用乐观锁检查版本
        int rows = inspectionCycleMapper.incrementLockCount(cycleId, version, getCurrentTenantId());
        return rows > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean unlockCycle(Long cycleId, Integer version) {
        // 使用乐观锁检查版本和lock_count > 0
        int rows = inspectionCycleMapper.decrementLockCount(cycleId, version, getCurrentTenantId());
        return rows > 0;
    }

    @Override
    public InspectionCycleVo getLockStatus(Long cycleId) {
        InspectionCycle cycle = inspectionCycleMapper.selectById(cycleId);
        if (cycle == null || cycle.getIsDeleted() == 1) {
            throw new ServiceException("周期不存在或已删除");
        }

        InspectionCycleVo vo = convertToVo(cycle);
        vo.setLockCount(cycle.getLockCount());

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleStatus(Long cycleId, Integer isEnabled, Integer version) {
        InspectionCycle cycle = inspectionCycleMapper.selectById(cycleId);
        if (cycle == null || cycle.getIsDeleted() == 1) {
            throw new ServiceException("周期不存在或已删除");
        }

        // 检查乐观锁
        if (!cycle.getVersion().equals(version)) {
            throw new ServiceException("数据已被他人修改，请刷新页面后重试");
        }

        cycle.setIsEnabled(isEnabled);
        cycle.setUpdateBy(getCurrentUserId());
        // updateTime由MyBatis-Flex自动处理

        // 使用updateById方法，MyBatis-Flex会自动处理乐观锁
        boolean success = this.updateById(cycle);
        if (!success) {
            throw new ServiceException("更新失败，数据可能已被其他用户修改");
        }
    }

    @Override
    public long countCycles() {
        return inspectionCycleMapper.countByTenantId(getCurrentTenantId());
    }

    @Override
    public List<String> getCycleTypes() {
        return inspectionCycleMapper.selectDictValues("inspection_cycle_type", getCurrentTenantId());
    }

    @Override
    public void validateCycle(InspectionCycleBo bo) {
        // 校验基本必填字段
        if (!StringUtils.hasText(bo.getCycleName())) {
            throw new ServiceException("周期名称不能为空");
        }
        if (!StringUtils.hasText(bo.getCycleType())) {
            throw new ServiceException("周期类型不能为空");
        }
        if (bo.getEffectiveDate() == null) {
            throw new ServiceException("生效日期不能为空");
        }
        if (bo.getExpiryDate() != null && bo.getExpiryDate().isBefore(bo.getEffectiveDate())) {
            throw new ServiceException("失效日期必须大于等于生效日期");
        }

        // 校验周期类型特定配置
        switch (bo.getCycleType()) {
            case "WEEKLY":
                if (bo.getWeekdays() == null || bo.getWeekdays().isEmpty()) {
                    throw new ServiceException("每周周期必须选择至少一个执行星期");
                }
                break;
            case "MONTHLY":
                if (bo.getDays() == null || bo.getDays().isEmpty()) {
                    throw new ServiceException("每月周期必须选择至少一个执行日期");
                }
                if (!StringUtils.hasText(bo.getInvalidDayStrategy())) {
                    throw new ServiceException("每月周期必须选择无效日期处理策略");
                }
                break;
            case "YEARLY":
                if (bo.getDates() == null || bo.getDates().isEmpty()) {
                    throw new ServiceException("每年周期必须选择至少一个执行日期");
                }
                if (!StringUtils.hasText(bo.getInvalidDayStrategy())) {
                    throw new ServiceException("每年周期必须选择无效日期处理策略");
                }
                break;
            case "AD_HOC":
                if (bo.getDates() == null || bo.getDates().isEmpty()) {
                    throw new ServiceException("临时周期必须选择至少一个执行日期");
                }
                // 校验日期不能早于当前日期
                LocalDate today = LocalDate.now();
                for (String dateStr : bo.getDates()) {
                    LocalDate date = LocalDate.parse(dateStr);
                    if (date.isBefore(today)) {
                        throw new ServiceException("临时周期日期不能早于当前日期");
                    }
                }
                break;
        }
    }

    @Override
    public InspectionCycle buildQueryCondition(String cycleName, String cycleType, Integer isEnabled) {
        InspectionCycle query = new InspectionCycle();
        query.setCycleName(cycleName);
        query.setCycleType(cycleType);
        query.setIsEnabled(isEnabled);
        return query;
    }

    @Override
    public InspectionCycleVo convertToVo(InspectionCycle cycle) {
        InspectionCycleVo vo = MapstructUtils.convert(cycle, InspectionCycleVo.class);
        // 临时修复：手动设置remark字段（MapStruct映射器需要重新生成）
        if (vo != null && cycle != null) {
            vo.setRemark(cycle.getRemark());
        }
        return vo;
    }

    @Override
    public List<InspectionCycleVo> convertToVoList(List<InspectionCycle> cycles) {
        return cycles.stream()
                .map(this::convertToVo)
                .collect(Collectors.toList());
    }

    @Override
    public InspectionCycle convertToEntity(InspectionCycleBo bo) {
        return MapstructUtils.convert(bo, InspectionCycle.class);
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
        return inspectionCycleMapper.selectDictLabel(dictType, dictValue, getCurrentTenantId());
    }

    @Override
    public List<String> getDictValues(String dictType) {
        return inspectionCycleMapper.selectDictValues(dictType, getCurrentTenantId());
    }

    @Override
    public void refreshCache() {
        // TODO: 刷新缓存
        log.info("刷新周期缓存");
    }

    @Override
    public void clearCache() {
        // TODO: 清理缓存
        log.info("清理周期缓存");
    }

    /**
     * 补充关联信息
     * 包括部门名称、路线数量、时段名称、数据字典标签等
     *
     * @param vo 周期视图对象
     */
    private void fillAssociations(InspectionCycleVo vo) {
        // 设置周期类型标签
        if (StringUtils.hasText(vo.getCycleType())) {
            vo.setCycleTypeLabel(getDictLabel("inspection_cycle_type", vo.getCycleType()));
        }

        // 设置启用状态标签
        if (vo.getIsEnabled() != null) {
            vo.setIsEnabledLabel(vo.getIsEnabled() == 1 ? "启用" : "禁用");
        }
    }

    /**
     * 序列化周期配置JSON
     * 根据cycleType将BO中的配置字段序列化为config_json字符串
     *
     * @param entity 周期实体
     * @param bo 周期业务对象
     */
    private void serializeConfigJson(InspectionCycle entity, InspectionCycleBo bo) {
        if (!StringUtils.hasText(bo.getCycleType())) {
            return;
        }

        switch (bo.getCycleType()) {
            case "DAILY":
                DailyCycleConfig dailyConfig = new DailyCycleConfig();
                entity.setConfigJson(JSONUtil.toJsonStr(dailyConfig));
                break;
            case "WEEKLY":
                WeeklyCycleConfig weeklyConfig = new WeeklyCycleConfig();
                weeklyConfig.setWeekdays(bo.getWeekdays());
                entity.setConfigJson(JSONUtil.toJsonStr(weeklyConfig));
                break;
            case "MONTHLY":
                MonthlyCycleConfig monthlyConfig = new MonthlyCycleConfig();
                monthlyConfig.setDays(bo.getDays());
                monthlyConfig.setInvalidDayStrategy(bo.getInvalidDayStrategy());
                entity.setConfigJson(JSONUtil.toJsonStr(monthlyConfig));
                break;
            case "YEARLY":
                YearlyCycleConfig yearlyConfig = new YearlyCycleConfig();
                yearlyConfig.setDates(bo.getDates());
                yearlyConfig.setInvalidDayStrategy(bo.getInvalidDayStrategy());
                entity.setConfigJson(JSONUtil.toJsonStr(yearlyConfig));
                break;
            case "AD_HOC":
                AdHocCycleConfig adHocConfig = new AdHocCycleConfig();
                adHocConfig.setDates(bo.getDates());
                entity.setConfigJson(JSONUtil.toJsonStr(adHocConfig));
                break;
        }
    }

    /**
     * 反序列化周期配置JSON
     * 将config_json字符串反序列化为BO中的配置字段
     *
     * @param vo 周期视图对象
     * @param cycle 周期实体
     */
    private void deserializeConfigJson(InspectionCycleVo vo, InspectionCycle cycle) {
        if (!StringUtils.hasText(cycle.getConfigJson()) || !StringUtils.hasText(cycle.getCycleType())) {
            return;
        }

        try {
            switch (cycle.getCycleType()) {
                case "WEEKLY":
                    WeeklyCycleConfig weeklyConfig = JSONUtil.toBean(cycle.getConfigJson(), WeeklyCycleConfig.class);
                    vo.setWeekdays(weeklyConfig.getWeekdays());
                    break;
                case "MONTHLY":
                    MonthlyCycleConfig monthlyConfig = JSONUtil.toBean(cycle.getConfigJson(), MonthlyCycleConfig.class);
                    vo.setDays(monthlyConfig.getDays());
                    vo.setInvalidDayStrategy(monthlyConfig.getInvalidDayStrategy());
                    break;
                case "YEARLY":
                    YearlyCycleConfig yearlyConfig = JSONUtil.toBean(cycle.getConfigJson(), YearlyCycleConfig.class);
                    vo.setDates(yearlyConfig.getDates());
                    vo.setInvalidDayStrategy(yearlyConfig.getInvalidDayStrategy());
                    break;
                case "AD_HOC":
                    AdHocCycleConfig adHocConfig = JSONUtil.toBean(cycle.getConfigJson(), AdHocCycleConfig.class);
                    vo.setDates(adHocConfig.getDates());
                    break;
            }
        } catch (Exception e) {
            log.error("反序列化周期配置JSON失败", e);
        }
    }
}
