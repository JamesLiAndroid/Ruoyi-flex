package com.ruoyi.inspection.util;

import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.inspection.domain.InspectionTimeSlot;
import com.ruoyi.inspection.domain.vo.InspectionTimeSlotVo;
import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.regex.Pattern;

/**
 * 时段验证器
 *
 * 提供时段信息相关的验证逻辑，包括：
 * - 时间格式验证（HH:mm）
 * - 时段逻辑验证（开始时间必须早于结束时间，除非跨天）
 * - 跨天时段验证
 * - 时段重叠验证
 * - 顺序号验证
 *
 * @author James (Developer Agent)
 * @date 2025-11-13
 */
@Component
public class TimeSlotValidator {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
    private static final Pattern TIME_PATTERN = Pattern.compile("^([01]\\d|2[0-3]):([0-5]\\d)$");

    /**
     * 验证时段信息
     */
    public void validateTimeSlot(InspectionTimeSlot slot) {
        if (slot == null) {
            throw new ServiceException("时段信息不能为空");
        }

        validateTimeFormat(slot.getStartTime(), "开始时间");
        validateTimeFormat(slot.getEndTime(), "结束时间");
        validateOrderNum(slot.getOrderNum());
        validateIsCrossDay(slot.getIsCrossDay());
        validateTimeLogic(slot.getStartTime(), slot.getEndTime(), slot.getIsCrossDay());
    }

    /**
     * 验证时段信息列表
     */
    public void validateTimeSlots(List<InspectionTimeSlot> slots) {
        if (slots == null || slots.isEmpty()) {
            return;
        }

        // 验证每个时段
        for (InspectionTimeSlot slot : slots) {
            validateTimeSlot(slot);
        }

        // 验证顺序号唯一性
        validateOrderNumUnique(slots);

        // 验证时段不重叠
        validateNoOverlap(slots);
    }

    /**
     * 验证时间格式（HH:mm）
     */
    public void validateTimeFormat(String time, String fieldName) {
        if (time == null || time.trim().isEmpty()) {
            throw new ServiceException(fieldName + "不能为空");
        }

        time = time.trim();
        if (!TIME_PATTERN.matcher(time).matches()) {
            throw new ServiceException(fieldName + "格式必须为HH:mm，例如：08:00、22:00");
        }

        try {
            LocalTime.parse(time, TIME_FORMATTER);
        } catch (DateTimeParseException e) {
            throw new ServiceException(fieldName + "格式无效：" + time);
        }
    }

    /**
     * 验证时段逻辑
     */
    public void validateTimeLogic(String startTime, String endTime, Integer isCrossDay) {
        if (startTime == null || endTime == null || isCrossDay == null) {
            return;
        }

        LocalTime start = LocalTime.parse(startTime, TIME_FORMATTER);
        LocalTime end = LocalTime.parse(endTime, TIME_FORMATTER);

        boolean isActuallyCrossDay = !end.isAfter(start);

        if (isCrossDay == 1) {
            // 跨天时段：结束时间必须小于等于开始时间
            if (end.isAfter(start)) {
                throw new ServiceException("跨天时段的结束时间必须小于等于开始时间");
            }
        } else {
            // 不跨天时段：结束时间必须大于开始时间
            if (!end.isAfter(start)) {
                throw new ServiceException("不跨天时段的结束时间必须大于开始时间");
            }
        }

        // 验证跨天标记与实际逻辑是否一致
        if (isActuallyCrossDay && isCrossDay != 1) {
            throw new ServiceException("时段实际为跨天时段，但跨天标记设置为否");
        }
        if (!isActuallyCrossDay && isCrossDay == 1) {
            throw new ServiceException("时段实际为不跨天时段，但跨天标记设置为是");
        }
    }

    /**
     * 验证顺序号
     */
    public void validateOrderNum(Integer orderNum) {
        if (orderNum == null) {
            throw new ServiceException("顺序号不能为空");
        }
        if (orderNum < 1) {
            throw new ServiceException("顺序号必须大于0");
        }
        if (orderNum > 999) {
            throw new ServiceException("顺序号不能超过999");
        }
    }

    /**
     * 验证跨天标记
     */
    public void validateIsCrossDay(Integer isCrossDay) {
        if (isCrossDay == null) {
            throw new ServiceException("是否跨天不能为空");
        }
        if (isCrossDay != 0 && isCrossDay != 1) {
            throw new ServiceException("是否跨天只能为0或1");
        }
    }

    /**
     * 验证顺序号唯一性
     */
    public void validateOrderNumUnique(List<InspectionTimeSlot> slots) {
        java.util.Set<Integer> orderNums = new java.util.HashSet<>();
        for (InspectionTimeSlot slot : slots) {
            if (!orderNums.add(slot.getOrderNum())) {
                throw new ServiceException("顺序号必须唯一，发现重复顺序号：" + slot.getOrderNum());
            }
        }
    }

    /**
     * 验证时段不重叠
     */
    public void validateNoOverlap(List<InspectionTimeSlot> slots) {
        if (slots.size() <= 1) {
            return;
        }

        // 按顺序号排序
        List<InspectionTimeSlot> sortedSlots = new java.util.ArrayList<>(slots);
        sortedSlots.sort(java.util.Comparator.comparing(InspectionTimeSlot::getOrderNum));

        for (int i = 0; i < sortedSlots.size() - 1; i++) {
            InspectionTimeSlot current = sortedSlots.get(i);
            InspectionTimeSlot next = sortedSlots.get(i + 1);

            if (isOverlapping(current, next)) {
                throw new ServiceException(String.format("时段重叠：第%d个时段（%s-%s）与第%d个时段（%s-%s）重叠",
                    current.getOrderNum(), current.getStartTime(), current.getEndTime(),
                    next.getOrderNum(), next.getStartTime(), next.getEndTime()));
            }
        }
    }

    /**
     * 判断两个时段是否重叠
     */
    private boolean isOverlapping(InspectionTimeSlot slot1, InspectionTimeSlot slot2) {
        LocalTime start1 = LocalTime.parse(slot1.getStartTime(), TIME_FORMATTER);
        LocalTime end1 = LocalTime.parse(slot1.getEndTime(), TIME_FORMATTER);
        LocalTime start2 = LocalTime.parse(slot2.getStartTime(), TIME_FORMATTER);
        LocalTime end2 = LocalTime.parse(slot2.getEndTime(), TIME_FORMATTER);

        // 处理跨天时段
        if (slot1.getIsCrossDay() == 1) {
            end1 = end1.plusHours(24);
        }
        if (slot2.getIsCrossDay() == 1) {
            end2 = end2.plusHours(24);
        }

        // 判断重叠：时段1的开始时间小于时段2的结束时间，且时段1的结束时间大于时段2的开始时间
        return start1.isBefore(end2) && end1.isAfter(start2);
    }

    /**
     * 验证时段是否可以删除
     */
    public void validateCanDelete(InspectionTimeSlot slot) {
        if (slot == null) {
            throw new ServiceException("时段信息不存在");
        }
        if (slot.getDeleted() == 1) {
            throw new ServiceException("时段信息已被删除");
        }
    }

    /**
     * 判断是否为跨天时段
     */
    public boolean isCrossDaySlot(String startTime, String endTime) {
        if (startTime == null || endTime == null) {
            return false;
        }
        LocalTime start = LocalTime.parse(startTime, TIME_FORMATTER);
        LocalTime end = LocalTime.parse(endTime, TIME_FORMATTER);
        return !end.isAfter(start);
    }

    /**
     * 获取时段持续时间（分钟）
     */
    public int getDurationMinutes(String startTime, String endTime, Integer isCrossDay) {
        if (startTime == null || endTime == null) {
            return 0;
        }

        LocalTime start = LocalTime.parse(startTime, TIME_FORMATTER);
        LocalTime end = LocalTime.parse(endTime, TIME_FORMATTER);

        if (isCrossDay != null && isCrossDay == 1) {
            end = end.plusHours(24);
        }

        return (int) java.time.Duration.between(start, end).toMinutes();
    }
}