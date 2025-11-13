package com.ruoyi.inspection.util;

import cn.hutool.core.util.StrUtil;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.inspection.domain.bo.InspectionItemBo;
import com.ruoyi.inspection.domain.vo.InspectionItemOption;
import com.ruoyi.inspection.mapper.InspectionItemMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 巡查项目校验工具类
 *
 * @author James (Developer Agent)
 * @date 2025-11-12
 */
@Component
@RequiredArgsConstructor
public class InspectionItemValidator {

    private final InspectionItemMapper inspectionItemMapper;

    /**
     * 校验项目名称格式和唯一性
     *
     * @param pointId 巡检点ID
     * @param itemName 项目名称
     * @param tenantId 租户ID
     * @param excludeItemId 排除的项目ID（编辑时使用，新增时传null）
     */
    public void validateItemName(Long pointId, String itemName, Long tenantId, Long excludeItemId) {
        if (StrUtil.isBlank(itemName)) {
            throw new ServiceException("项目名称不能为空");
        }
        if (itemName.length() > 100) {
            throw new ServiceException("项目名称长度不能超过100个字符");
        }

        // 检查唯一性
        int count = inspectionItemMapper.countByName(pointId, itemName, tenantId, excludeItemId);
        if (count > 0) {
            throw new ServiceException("同一巡检点内已存在相同名称的巡查项目");
        }
    }

    /**
     * 校验顺序号唯一性
     *
     * @param pointId 巡检点ID
     * @param orderNum 顺序号
     * @param tenantId 租户ID
     * @param excludeItemId 排除的项目ID（编辑时使用，新增时传null）
     */
    public void validateOrderNum(Long pointId, Integer orderNum, Long tenantId, Long excludeItemId) {
        if (orderNum == null || orderNum < 1) {
            throw new ServiceException("顺序号必须大于0");
        }

        // 检查唯一性
        int count = inspectionItemMapper.countByOrderNum(pointId, orderNum, tenantId, excludeItemId);
        if (count > 0) {
            throw new ServiceException("同一巡检点内已存在相同顺序号的巡查项目");
        }
    }

    /**
     * 校验状态型配置
     *
     * @param bo 巡查项目业务对象
     */
    public void validateStatusType(InspectionItemBo bo) {
        List<InspectionItemOption> options = bo.getOptions();

        // 至少2个可选项
        if (options == null || options.size() < 2) {
            throw new ServiceException("状态型巡查项目至少需要配置2个可选项");
        }

        // 最多10个可选项
        if (options.size() > 10) {
            throw new ServiceException("状态型巡查项目最多配置10个可选项");
        }

        // 可选项名称不能重复
        Set<String> nameSet = new HashSet<>();
        for (InspectionItemOption option : options) {
            if (StrUtil.isBlank(option.getName())) {
                throw new ServiceException("可选项名称不能为空");
            }
            if (option.getName().length() > 20) {
                throw new ServiceException("可选项名称长度不能超过20个字符");
            }
            if (!nameSet.add(option.getName())) {
                throw new ServiceException("可选项名称不能重复：" + option.getName());
            }
        }

        // 校验默认值
        if (StrUtil.isNotBlank(bo.getDefaultValue())) {
            boolean validDefault = options.stream()
                    .anyMatch(opt -> opt.getName().equals(bo.getDefaultValue()));
            if (!validDefault) {
                throw new ServiceException("默认值必须是配置的可选项之一");
            }
        }
    }

    /**
     * 校验数值型配置
     *
     * @param bo 巡查项目业务对象
     */
    public void validateNumericType(InspectionItemBo bo) {
        BigDecimal minValue = bo.getMinValue();
        BigDecimal maxValue = bo.getMaxValue();

        // 校验最小值 < 最大值
        if (minValue != null && maxValue != null) {
            if (minValue.compareTo(maxValue) >= 0) {
                throw new ServiceException("最小值必须小于最大值");
            }
        }

        // 校验默认值在范围内
        if (StrUtil.isNotBlank(bo.getDefaultValue())) {
            try {
                BigDecimal defaultValue = new BigDecimal(bo.getDefaultValue());

                if (minValue != null && defaultValue.compareTo(minValue) < 0) {
                    throw new ServiceException("默认值不能小于最小值");
                }
                if (maxValue != null && defaultValue.compareTo(maxValue) > 0) {
                    throw new ServiceException("默认值不能大于最大值");
                }
            } catch (NumberFormatException e) {
                throw new ServiceException("数值型巡查项目的默认值必须是有效的数字");
            }
        }

        // 校验小数位数
        Integer decimalPlaces = bo.getDecimalPlaces();
        if (decimalPlaces != null && (decimalPlaces < 0 || decimalPlaces > 4)) {
            throw new ServiceException("小数位数必须在0-4之间");
        }
    }

    /**
     * 根据类型校验默认值
     *
     * @param bo 巡查项目业务对象
     */
    public void validateDefaultValue(InspectionItemBo bo) {
        String itemType = bo.getItemType();
        String defaultValue = bo.getDefaultValue();

        if (StrUtil.isBlank(defaultValue)) {
            return; // 默认值为空是允许的
        }

        // 检查长度
        if (defaultValue.length() > 500) {
            throw new ServiceException("默认值长度不能超过500个字符");
        }

        // 状态型：默认值必须在可选项中
        if ("status".equals(itemType)) {
            // 在validateStatusType中已经校验
            return;
        }

        // 数值型：默认值必须是数字
        if ("numeric".equals(itemType)) {
            try {
                new BigDecimal(defaultValue);
            } catch (NumberFormatException e) {
                throw new ServiceException("数值型巡查项目的默认值必须是有效的数字");
            }
        }

        // 文本型：无额外校验
    }

}
