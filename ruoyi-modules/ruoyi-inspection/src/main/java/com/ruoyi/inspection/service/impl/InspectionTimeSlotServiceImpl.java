package com.ruoyi.inspection.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.MapstructUtils;
import com.ruoyi.common.orm.core.service.impl.BaseServiceImpl;
import com.ruoyi.common.security.utils.LoginHelper;
import com.ruoyi.inspection.domain.bo.BatchGenerateSlotBo;
import com.ruoyi.inspection.domain.bo.InspectionTimeSlotBo;
import com.ruoyi.inspection.domain.InspectionTimeSlot;
import com.ruoyi.inspection.domain.vo.InspectionTimeSlotVo;
import com.ruoyi.inspection.domain.vo.TimeSlotPreviewVo;
import com.ruoyi.inspection.mapper.InspectionTimeSlotMapper;
import com.ruoyi.inspection.service.IInspectionTimeSlotService;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 时段信息服务实现类
 *
 * 实现时段信息相关的业务逻辑，包括：
 * - 基础CRUD操作
 * - 批量生成算法（核心功能）
 * - 上移下移功能（顺序调整）
 * - 跨天时段判断逻辑
 * - 多租户支持
 * - 乐观锁并发控制
 *
 * @author James (Developer Agent)
 * @date 2025-11-13
 */
@Service
@RequiredArgsConstructor
public class InspectionTimeSlotServiceImpl extends BaseServiceImpl<InspectionTimeSlotMapper, InspectionTimeSlot>
        implements IInspectionTimeSlotService {

    @Resource
    private InspectionTimeSlotMapper inspectionTimeSlotMapper;

    @Override
    public List<InspectionTimeSlotVo> listSlotsByPeriodId(Long periodId) {
        Long tenantId = getCurrentTenantId();
        List<InspectionTimeSlot> slots = inspectionTimeSlotMapper.selectByPeriodId(periodId, tenantId);
        return convertToVoList(slots);
    }

    @Override
    public List<InspectionTimeSlotVo> listSlotsDetailByPeriodId(Long periodId) {
        Long tenantId = getCurrentTenantId();
        List<InspectionTimeSlot> slots = inspectionTimeSlotMapper.selectDetailByPeriodId(periodId, tenantId);
        return convertToVoList(slots);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createTimeSlot(InspectionTimeSlotBo bo) {
        // 数据验证
        validateTimeSlot(bo);

        // 检查顺序号唯一性
        if (!isOrderNumUnique(bo.getPeriodId(), bo.getOrderNum(), null)) {
            throw new ServiceException("顺序号已存在");
        }

        // 转换为实体对象
        InspectionTimeSlot entity = convertToEntity(bo);

        // 设置默认值
        entity.setDeleted(0);
        entity.setCreateBy(getCurrentUserId());
        entity.setCreateTime(new Date());
        entity.setUpdateBy(getCurrentUserId());
        entity.setUpdateTime(new Date());

        // 保存到数据库
        int rows = inspectionTimeSlotMapper.insert(entity);
        if (rows == 0) {
            throw new ServiceException("新增时段信息失败");
        }

        return entity.getSlotId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTimeSlot(InspectionTimeSlotBo bo) {
        // 数据验证
        validateTimeSlot(bo);

        // 检查存在性
        InspectionTimeSlot existing = inspectionTimeSlotMapper.selectOneById(bo.getSlotId());
        if (existing == null || existing.getDeleted() == 1) {
            throw new ServiceException("时段信息不存在");
        }

        // 检查顺序号唯一性（排除自身）
        if (!isOrderNumUnique(bo.getPeriodId(), bo.getOrderNum(), bo.getSlotId())) {
            throw new ServiceException("顺序号已存在");
        }

        // 转换为实体对象
        InspectionTimeSlot entity = convertToEntity(bo);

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
    public void deleteTimeSlot(Long slotId) {
        // 检查存在性
        InspectionTimeSlot existing = inspectionTimeSlotMapper.selectOneById(slotId);
        if (existing == null || existing.getDeleted() == 1) {
            throw new ServiceException("时段信息不存在");
        }

        // 逻辑删除（软删除）
        existing.setDeleted(1);
        existing.setUpdateBy(getCurrentUserId());
        existing.setUpdateTime(new Date());

        boolean success = this.updateById(existing);
        if (!success) {
            throw new ServiceException("删除时段信息失败");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchDeleteTimeSlot(List<Long> slotIds) {
        if (slotIds == null || slotIds.isEmpty()) {
            return;
        }

        // 逐个检查并删除
        for (Long slotId : slotIds) {
            deleteTimeSlot(slotId);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void moveUp(Long slotId) {
        Long tenantId = getCurrentTenantId();

        // 1. 获取当前时段信息（带悲观锁）
        InspectionTimeSlot currentSlot = inspectionTimeSlotMapper.selectByIdForUpdate(slotId);
        if (ObjectUtil.isNull(currentSlot)) {
            throw new ServiceException("时段信息不存在");
        }

        // 2. 获取同一时段定义的所有时段信息（按顺序号排序）
        List<InspectionTimeSlot> allSlots = inspectionTimeSlotMapper.selectByPeriodId(currentSlot.getPeriodId(), tenantId);
        if (allSlots.size() <= 1) {
            throw new ServiceException("只有一个时段信息，无法移动");
        }

        // 3. 找到当前时段信息的索引和前一个时段信息
        int currentIndex = -1;
        InspectionTimeSlot prevSlot = null;
        for (int i = 0; i < allSlots.size(); i++) {
            if (allSlots.get(i).getSlotId().equals(slotId)) {
                currentIndex = i;
                if (i > 0) {
                    prevSlot = allSlots.get(i - 1);
                }
                break;
            }
        }

        // 4. 如果已经是第一个，无法上移
        if (currentIndex <= 0 || prevSlot == null) {
            throw new ServiceException("该时段信息已经是第一个，无法上移");
        }

        // 5. 对前一个时段信息也加悲观锁
        prevSlot = inspectionTimeSlotMapper.selectByIdForUpdate(prevSlot.getSlotId());

        // 6. 交换顺序号
        Integer temp = currentSlot.getOrderNum();
        currentSlot.setOrderNum(prevSlot.getOrderNum());
        prevSlot.setOrderNum(temp);

        // 7. 更新两条记录（使用乐观锁）
        currentSlot.setUpdateBy(getCurrentUserId());
        currentSlot.setUpdateTime(new Date());
        prevSlot.setUpdateBy(getCurrentUserId());
        prevSlot.setUpdateTime(new Date());

        boolean success1 = this.updateById(currentSlot);
        boolean success2 = this.updateById(prevSlot);

        if (!success1 || !success2) {
            throw new ServiceException("数据已被修改，请刷新后重试");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void moveDown(Long slotId) {
        Long tenantId = getCurrentTenantId();

        // 1. 获取当前时段信息（带悲观锁）
        InspectionTimeSlot currentSlot = inspectionTimeSlotMapper.selectByIdForUpdate(slotId);
        if (ObjectUtil.isNull(currentSlot)) {
            throw new ServiceException("时段信息不存在");
        }

        // 2. 获取同一时段定义的所有时段信息（按顺序号排序）
        List<InspectionTimeSlot> allSlots = inspectionTimeSlotMapper.selectByPeriodId(currentSlot.getPeriodId(), tenantId);
        if (allSlots.size() <= 1) {
            throw new ServiceException("只有一个时段信息，无法移动");
        }

        // 3. 找到当前时段信息的索引和下一个时段信息
        int currentIndex = -1;
        InspectionTimeSlot nextSlot = null;
        for (int i = 0; i < allSlots.size(); i++) {
            if (allSlots.get(i).getSlotId().equals(slotId)) {
                currentIndex = i;
                if (i < allSlots.size() - 1) {
                    nextSlot = allSlots.get(i + 1);
                }
                break;
            }
        }

        // 4. 如果已经是最后一个，无法下移
        if (currentIndex >= allSlots.size() - 1 || nextSlot == null) {
            throw new ServiceException("该时段信息已经是最后一个，无法下移");
        }

        // 5. 对下一个时段信息也加悲观锁
        nextSlot = inspectionTimeSlotMapper.selectByIdForUpdate(nextSlot.getSlotId());

        // 6. 交换顺序号
        Integer temp = currentSlot.getOrderNum();
        currentSlot.setOrderNum(nextSlot.getOrderNum());
        nextSlot.setOrderNum(temp);

        // 7. 更新两条记录（使用乐观锁）
        currentSlot.setUpdateBy(getCurrentUserId());
        currentSlot.setUpdateTime(new Date());
        nextSlot.setUpdateBy(getCurrentUserId());
        nextSlot.setUpdateTime(new Date());

        boolean success1 = this.updateById(currentSlot);
        boolean success2 = this.updateById(nextSlot);

        if (!success1 || !success2) {
            throw new ServiceException("数据已被修改，请刷新后重试");
        }
    }

    @Override
    public List<TimeSlotPreviewVo> batchGeneratePreview(BatchGenerateSlotBo bo) {
        // 数据验证
        if (bo == null || bo.getPeriodId() == null || bo.getStartDate() == null ||
            bo.getStartTime() == null || bo.getIntervalMinutes() == null || bo.getCount() == null) {
            throw new ServiceException("批量生成参数不完整");
        }

        if (bo.getIntervalMinutes() <= 0) {
            throw new ServiceException("执行间隔必须大于0");
        }

        if (bo.getCount() <= 0 || bo.getCount() > 100) {
            throw new ServiceException("执行次数必须在1-100之间");
        }

        List<TimeSlotPreviewVo> previews = new ArrayList<>();

        try {
            // 解析输入参数
            LocalDate currentDate = LocalDate.parse(bo.getStartDate());
            LocalTime currentTime = LocalTime.parse(bo.getStartTime());
            int interval = bo.getIntervalMinutes(); // 分钟
            int count = bo.getCount();

            // 循环生成N个时段
            for (int i = 1; i <= count; i++) {
                TimeSlotPreviewVo preview = new TimeSlotPreviewVo();
                preview.setOrderNum(i);

                // 计算开始和结束时间
                LocalDateTime startDateTime = LocalDateTime.of(currentDate, currentTime);
                LocalDateTime endDateTime = startDateTime.plusMinutes(interval);

                // 设置预览数据（包含日期）
                DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
                preview.setStartDateTime(startDateTime.format(dateTimeFormatter));
                preview.setEndDateTime(endDateTime.format(dateTimeFormatter));

                // 设置保存到数据库的时间（仅HH:mm）
                DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
                preview.setStartTime(currentTime.format(timeFormatter));
                preview.setEndTime(endDateTime.toLocalTime().format(timeFormatter));

                // 判断跨天：结束日期 > 开始日期
                if (endDateTime.toLocalDate().isAfter(startDateTime.toLocalDate())) {
                    preview.setIsCrossDay(1);
                } else {
                    preview.setIsCrossDay(0);
                }

                previews.add(preview);

                // 更新下一个时段的开始时间
                currentDate = endDateTime.toLocalDate();
                currentTime = endDateTime.toLocalTime();
            }

        } catch (Exception e) {
            throw new ServiceException("批量生成预览失败：" + e.getMessage());
        }

        return previews;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchGenerateSave(BatchGenerateSlotBo bo) {
        // 生成预览数据
        List<TimeSlotPreviewVo> previews = batchGeneratePreview(bo);

        if (previews == null || previews.isEmpty()) {
            throw new ServiceException("没有可保存的时段信息");
        }

        // 获取下一个顺序号
        Integer nextOrderNum = getNextOrderNum(bo.getPeriodId());

        // 转换为实体对象并批量保存
        List<InspectionTimeSlot> slots = new ArrayList<>();
        for (TimeSlotPreviewVo preview : previews) {
            InspectionTimeSlot slot = new InspectionTimeSlot();
            slot.setPeriodId(bo.getPeriodId());
            slot.setStartTime(preview.getStartTime());
            slot.setEndTime(preview.getEndTime());
            slot.setOrderNum(nextOrderNum++);
            slot.setIsCrossDay(preview.getIsCrossDay());

            // 设置默认值
            slot.setDeleted(0);
            slot.setCreateBy(getCurrentUserId());
            slot.setCreateTime(new Date());
            slot.setUpdateBy(getCurrentUserId());
            slot.setUpdateTime(new Date());

            slots.add(slot);
        }

        // 批量插入
        if (!slots.isEmpty()) {
            int rows = inspectionTimeSlotMapper.batchInsert(slots);
            if (rows != slots.size()) {
                throw new ServiceException("批量保存时段信息失败");
            }
        }
    }

    @Override
    public InspectionTimeSlotVo getTimeSlotDetail(Long slotId) {
        InspectionTimeSlot slot = inspectionTimeSlotMapper.selectOneById(slotId);
        if (slot == null || slot.getDeleted() == 1) {
            throw new ServiceException("时段信息不存在");
        }

        return convertToVo(slot);
    }

    @Override
    public Integer getNextOrderNum(Long periodId) {
        Integer maxOrderNum = inspectionTimeSlotMapper.selectMaxOrderNum(periodId, getCurrentTenantId());
        return maxOrderNum != null ? maxOrderNum + 1 : 1;
    }

    @Override
    public boolean isOrderNumUnique(Long periodId, Integer orderNum, Long excludeSlotId) {
        if (excludeSlotId == null) {
            excludeSlotId = -1L;
        }
        int count = inspectionTimeSlotMapper.countByOrderNum(periodId, orderNum, getCurrentTenantId(), excludeSlotId);
        return count == 0;
    }

    @Override
    public void validateTimeSlot(InspectionTimeSlotBo bo) {
        if (bo == null) {
            throw new ServiceException("时段信息不能为空");
        }

        // 时段定义ID验证
        if (bo.getPeriodId() == null) {
            throw new ServiceException("所属时段定义不能为空");
        }

        // 开始时间验证
        if (bo.getStartTime() == null || bo.getStartTime().trim().isEmpty()) {
            throw new ServiceException("开始时间不能为空");
        }
        if (!isValidTimeFormat(bo.getStartTime())) {
            throw new ServiceException("开始时间格式必须为HH:mm");
        }

        // 结束时间验证
        if (bo.getEndTime() == null || bo.getEndTime().trim().isEmpty()) {
            throw new ServiceException("结束时间不能为空");
        }
        if (!isValidTimeFormat(bo.getEndTime())) {
            throw new ServiceException("结束时间格式必须为HH:mm");
        }

        // 顺序号验证
        if (bo.getOrderNum() == null) {
            throw new ServiceException("顺序号不能为空");
        }
        if (bo.getOrderNum() <= 0) {
            throw new ServiceException("顺序号必须大于0");
        }

        // 是否跨天验证
        if (bo.getIsCrossDay() == null) {
            throw new ServiceException("是否跨天不能为空");
        }
        if (bo.getIsCrossDay() != 0 && bo.getIsCrossDay() != 1) {
            throw new ServiceException("是否跨天必须为0或1");
        }

        // 跨天逻辑验证
        if (bo.getIsCrossDay() == 0) {
            // 不跨天时段：endTime > startTime
            if (!validateNotCrossDaySlot(bo.getStartTime(), bo.getEndTime())) {
                throw new ServiceException("不跨天时段的结束时间必须大于开始时间");
            }
        } else {
            // 跨天时段：endTime <= startTime
            if (!validateCrossDaySlot(bo.getStartTime(), bo.getEndTime())) {
                throw new ServiceException("跨天时段的结束时间必须小于或等于开始时间，表示次日的时间");
            }
        }
    }

    @Override
    public boolean isCrossDaySlot(String startTime, String endTime) {
        if (!isValidTimeFormat(startTime) || !isValidTimeFormat(endTime)) {
            return false;
        }
        return endTime.compareTo(startTime) <= 0;
    }

    @Override
    public boolean isNotCrossDaySlot(String startTime, String endTime) {
        if (!isValidTimeFormat(startTime) || !isValidTimeFormat(endTime)) {
            return false;
        }
        return endTime.compareTo(startTime) > 0;
    }

    @Override
    public boolean validateCrossDaySlot(String startTime, String endTime) {
        return isCrossDaySlot(startTime, endTime);
    }

    @Override
    public boolean validateNotCrossDaySlot(String startTime, String endTime) {
        return isNotCrossDaySlot(startTime, endTime);
    }

    @Override
    public long countSlotsByPeriodId(Long periodId) {
        return inspectionTimeSlotMapper.countByPeriodId(periodId, getCurrentTenantId());
    }

    @Override
    public int countCrossDaySlots(Long periodId) {
        return inspectionTimeSlotMapper.countCrossDaySlots(periodId, getCurrentTenantId());
    }

    @Override
    public int countNonCrossDaySlots(Long periodId) {
        return inspectionTimeSlotMapper.countNonCrossDaySlots(periodId, getCurrentTenantId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteByPeriodId(Long periodId) {
        inspectionTimeSlotMapper.deleteByPeriodId(periodId, getCurrentTenantId());
    }

    @Override
    public InspectionTimeSlotVo convertToVo(InspectionTimeSlot slot) {
        if (slot == null) {
            return null;
        }

        return MapstructUtils.convert(slot, InspectionTimeSlotVo.class);
    }

    @Override
    public List<InspectionTimeSlotVo> convertToVoList(List<InspectionTimeSlot> slots) {
        if (slots == null || slots.isEmpty()) {
            return new ArrayList<>();
        }

        return slots.stream()
                .map(this::convertToVo)
                .collect(Collectors.toList());
    }

    @Override
    public InspectionTimeSlot convertToEntity(InspectionTimeSlotBo bo) {
        if (bo == null) {
            return null;
        }

        return MapstructUtils.convert(bo, InspectionTimeSlot.class);
    }

    @Override
    public TimeSlotPreviewVo convertToPreviewVo(Integer orderNum, String startDateTime, String endDateTime,
                                              String startTime, String endTime, Integer isCrossDay) {
        TimeSlotPreviewVo vo = new TimeSlotPreviewVo();
        vo.setOrderNum(orderNum);
        vo.setStartDateTime(startDateTime);
        vo.setEndDateTime(endDateTime);
        vo.setStartTime(startTime);
        vo.setEndTime(endTime);
        vo.setIsCrossDay(isCrossDay);
        return vo;
    }

    @Override
    public Long getCurrentTenantId() {
        return LoginHelper.getTenantId();
    }

    @Override
    public Long getCurrentUserId() {
        return LoginHelper.getUserId();
    }

    /**
     * 验证时间格式（HH:mm）
     */
    public boolean isValidTimeFormat(String time) {
        if (time == null || time.length() != 5) {
            return false;
        }
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
            LocalTime.parse(time, formatter);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 计算时间差（分钟）
     */
    public int calculateTimeDifference(String startTime, String endTime) {
        if (!isValidTimeFormat(startTime) || !isValidTimeFormat(endTime)) {
            return 0;
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        LocalTime start = LocalTime.parse(startTime, formatter);
        LocalTime end = LocalTime.parse(endTime, formatter);

        // 处理跨天情况
        if (end.isBefore(start)) {
            // 跨天：计算到24:00的时间 + 从00:00到end的时间
            LocalTime midnight = LocalTime.of(23, 59);
            int toMidnight = (int) java.time.Duration.between(start, midnight).toMinutes() + 1;
            int fromMidnight = (int) java.time.Duration.between(LocalTime.of(0, 0), end).toMinutes();
            return toMidnight + fromMidnight;
        } else {
            // 不跨天
            return (int) java.time.Duration.between(start, end).toMinutes();
        }
    }

    /**
     * 时间加法（加上指定分钟数）
     */
    public String addMinutes(String time, int minutes) {
        if (!isValidTimeFormat(time)) {
            return time;
        }

        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
            LocalTime localTime = LocalTime.parse(time, formatter);
            LocalTime newTime = localTime.plusMinutes(minutes);

            // 处理跨天情况（超过24小时）
            if (newTime.getHour() >= 24) {
                newTime = newTime.minusHours(24);
            }

            return newTime.format(formatter);
        } catch (Exception e) {
            return time;
        }
    }
}