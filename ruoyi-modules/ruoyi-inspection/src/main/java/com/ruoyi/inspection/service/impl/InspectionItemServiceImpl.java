package com.ruoyi.inspection.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.MapstructUtils;
import com.ruoyi.common.orm.core.service.impl.BaseServiceImpl;
import com.ruoyi.common.security.utils.LoginHelper;
import com.ruoyi.inspection.domain.InspectionItem;
import com.ruoyi.inspection.domain.bo.InspectionItemBo;
import com.ruoyi.inspection.domain.vo.InspectionItemOption;
import com.ruoyi.inspection.domain.vo.InspectionItemVo;
import com.ruoyi.inspection.mapper.InspectionItemMapper;
import com.ruoyi.inspection.service.IInspectionItemService;
import com.ruoyi.inspection.util.InspectionItemValidator;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 巡查项目Service实现类
 *
 * @author James (Developer Agent)
 * @date 2025-11-12
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class InspectionItemServiceImpl extends BaseServiceImpl<InspectionItemMapper, InspectionItem> implements IInspectionItemService {

    @Resource
    private InspectionItemMapper inspectionItemMapper;

    @Autowired
    private InspectionItemValidator itemValidator;

    /**
     * 查询巡检点的所有巡查项目（按顺序号排序）
     *
     * @param pointId 巡检点ID
     * @return 巡查项目列表
     */
    @Override
    public List<InspectionItemVo> listByPointId(Long pointId) {
        Long tenantId = LoginHelper.getTenantId();
        List<InspectionItem> items = inspectionItemMapper.selectByPointId(pointId, tenantId);

        // 转换为Vo并填充显示字段
        return items.stream().map(this::convertToVo).collect(Collectors.toList());
    }

    /**
     * 根据ID查询巡查项目详情
     *
     * @param itemId 项目ID
     * @return 巡查项目详情
     */
    @Override
    public InspectionItemVo getItemDetail(Long itemId) {
        InspectionItem item = this.getById(itemId);
        if (ObjectUtil.isNull(item)) {
            throw new ServiceException("巡查项目不存在");
        }

        return convertToVo(item);
    }

    /**
     * 创建巡查项目
     *
     * @param bo 巡查项目业务对象
     * @return 创建成功的项目ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createItem(InspectionItemBo bo) {
        Long tenantId = LoginHelper.getTenantId();

        // 1. 自动生成顺序号（如果未提供）
        if (bo.getOrderNum() == null) {
            // 获取当前最大顺序号，新项目的顺序号为最大值+1
            Integer maxOrderNum = inspectionItemMapper.selectMaxOrderNum(bo.getPointId(), tenantId);
            bo.setOrderNum(maxOrderNum + 1);
        } else {
            // 如果指定了顺序号，确保它在有效范围内
            Integer maxOrderNum = inspectionItemMapper.selectMaxOrderNum(bo.getPointId(), tenantId);
            if (bo.getOrderNum() > maxOrderNum + 1) {
                bo.setOrderNum(maxOrderNum + 1);
            }
        }

        // 2. 校验项目名称唯一性
        itemValidator.validateItemName(bo.getPointId(), bo.getItemName(), tenantId, null);

        // 3. 校验顺序号唯一性
        itemValidator.validateOrderNum(bo.getPointId(), bo.getOrderNum(), tenantId, null);

        // 4. 根据类型执行不同校验
        String itemType = bo.getItemType();
        if ("status".equals(itemType)) {
            // 状态型：校验可选项
            itemValidator.validateStatusType(bo);
        } else if ("numeric".equals(itemType)) {
            // 数值型：校验数值范围
            itemValidator.validateNumericType(bo);
        }

        // 5. 校验默认值
        itemValidator.validateDefaultValue(bo);

        // 6. 转换为实体
        InspectionItem item = MapstructUtils.convert(bo, InspectionItem.class);

        // 7. 状态型：序列化options为JSON
        if ("status".equals(itemType) && bo.getOptions() != null) {
            item.setOptionsJson(JSONUtil.toJsonStr(bo.getOptions()));
        }

        // 8. 数值型：设置默认小数位数
        if ("numeric".equals(itemType) && item.getDecimalPlaces() == null) {
            item.setDecimalPlaces(2); // 默认保留2位小数
        }

        // 9. 保存（BaseEntity会自动填充tenant_id、version、create_time等）
        this.save(item);

        return item.getItemId();
    }

    /**
     * 更新巡查项目
     *
     * @param bo 巡查项目业务对象
     * @return 更新成功返回true
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateItem(InspectionItemBo bo) {
        Long tenantId = LoginHelper.getTenantId();

        // 1. 检查项目是否存在
        InspectionItem existItem = this.getById(bo.getItemId());
        if (ObjectUtil.isNull(existItem)) {
            throw new ServiceException("巡查项目不存在");
        }

        // 2. 校验项目名称唯一性（排除自身）
        itemValidator.validateItemName(bo.getPointId(), bo.getItemName(), tenantId, bo.getItemId());

        // 3. 校验顺序号唯一性（排除自身）
        itemValidator.validateOrderNum(bo.getPointId(), bo.getOrderNum(), tenantId, bo.getItemId());

        // 4. 根据类型执行不同校验
        String itemType = bo.getItemType();
        if ("status".equals(itemType)) {
            itemValidator.validateStatusType(bo);
        } else if ("numeric".equals(itemType)) {
            itemValidator.validateNumericType(bo);
        }

        // 5. 校验默认值
        itemValidator.validateDefaultValue(bo);

        // 6. 转换为实体
        InspectionItem item = MapstructUtils.convert(bo, InspectionItem.class);

        // 7. 状态型：序列化options为JSON
        if ("status".equals(itemType) && bo.getOptions() != null) {
            item.setOptionsJson(JSONUtil.toJsonStr(bo.getOptions()));
        } else if (!"status".equals(itemType)) {
            // 非状态型：清空options字段
            item.setOptionsJson(null);
        }

        // 8. 更新（MyBatis-Flex会自动处理乐观锁version字段）
        boolean updated = this.updateById(item);
        if (!updated) {
            throw new ServiceException("数据已被他人修改，请刷新页面后重试");
        }

        return true;
    }

    /**
     * 批量删除巡查项目
     *
     * @param itemIds 项目ID数组
     * @return 删除成功返回true
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteItems(Long[] itemIds) {
        if (ObjectUtil.isEmpty(itemIds)) {
            throw new ServiceException("请选择要删除的巡查项目");
        }

        // 逐个删除（物理删除）
        for (Long itemId : itemIds) {
            InspectionItem item = this.getById(itemId);
            if (ObjectUtil.isNull(item)) {
                continue; // 跳过不存在的记录
            }

            // 物理删除
            this.removeById(itemId);
        }

        return true;
    }

    /**
     * 上移巡查项目
     * 使用悲观锁确保并发安全，直接交换两个项目的顺序号
     *
     * @param itemId 项目ID
     * @return 移动成功返回true
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean moveUp(Long itemId) {
        Long tenantId = LoginHelper.getTenantId();

        // 1. 获取当前项目（带悲观锁）
        InspectionItem currentItem = inspectionItemMapper.selectByIdForUpdate(itemId);
        if (ObjectUtil.isNull(currentItem)) {
            throw new ServiceException("巡查项目不存在");
        }

        // 2. 获取同一巡检点的所有项目（按顺序号排序）
        List<InspectionItem> allItems = inspectionItemMapper.selectByPointId(currentItem.getPointId(), tenantId);
        if (allItems.size() <= 1) {
            throw new ServiceException("只有一个项目，无法移动");
        }

        // 3. 找到当前项目的索引和前一个项目
        int currentIndex = -1;
        InspectionItem prevItem = null;
        for (int i = 0; i < allItems.size(); i++) {
            if (allItems.get(i).getItemId().equals(itemId)) {
                currentIndex = i;
                if (i > 0) {
                    prevItem = allItems.get(i - 1);
                }
                break;
            }
        }

        // 4. 如果已经是第一个，无法上移
        if (currentIndex <= 0 || prevItem == null) {
            throw new ServiceException("该项目已经是第一个，无法上移");
        }

        // 5. 对前一个项目也加悲观锁（确保两个项目都被锁定）
        prevItem = inspectionItemMapper.selectByIdForUpdate(prevItem.getItemId());

        // 6. 重排序策略：先重新分配所有顺序号，再交换目标项目
        // 核心思路：确保所有顺序号都是连续的，然后直接交换两个项目

        // 第一步：重新分配所有项目的顺序号（1, 2, 3...）
        List<InspectionItem> itemsToReorder = new ArrayList<>();
        for (int i = 0; i < allItems.size(); i++) {
            InspectionItem item = allItems.get(i);
            Integer newOrderNum = i + 1; // 从1开始
            if (!item.getOrderNum().equals(newOrderNum)) {
                item.setOrderNum(newOrderNum);
                itemsToReorder.add(item);
            }
        }

        // 批量更新重新排序的项目
        if (!itemsToReorder.isEmpty()) {
            this.updateBatch(itemsToReorder);
        }

        // 第二步：现在所有顺序号都是连续的，直接交换两个目标项目
        // 重新获取更新后的项目（顺序号已变更）
        Integer currentNewOrderNum = currentIndex + 1; // 当前项目的新顺序号
        Integer prevNewOrderNum = currentIndex; // 前一个项目的新顺序号

        // 直接交换两个项目的顺序号
        currentItem.setOrderNum(prevNewOrderNum);
        prevItem.setOrderNum(currentNewOrderNum);

        // 更新两个项目
        this.updateById(currentItem);
        this.updateById(prevItem);

        return true;
    }

    /**
     * 下移巡查项目
     * 使用悲观锁确保并发安全，直接交换两个项目的顺序号
     *
     * @param itemId 项目ID
     * @return 移动成功返回true
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean moveDown(Long itemId) {
        Long tenantId = LoginHelper.getTenantId();

        // 1. 获取当前项目（带悲观锁）
        InspectionItem currentItem = inspectionItemMapper.selectByIdForUpdate(itemId);
        if (ObjectUtil.isNull(currentItem)) {
            throw new ServiceException("巡查项目不存在");
        }

        // 2. 获取同一巡检点的所有项目（按顺序号排序）
        List<InspectionItem> allItems = inspectionItemMapper.selectByPointId(currentItem.getPointId(), tenantId);
        if (allItems.size() <= 1) {
            throw new ServiceException("只有一个项目，无法移动");
        }

        // 3. 找到当前项目的索引和后一个项目
        int currentIndex = -1;
        InspectionItem nextItem = null;
        for (int i = 0; i < allItems.size(); i++) {
            if (allItems.get(i).getItemId().equals(itemId)) {
                currentIndex = i;
                if (i < allItems.size() - 1) {
                    nextItem = allItems.get(i + 1);
                }
                break;
            }
        }

        // 4. 如果已经是最后一个，无法下移
        if (currentIndex < 0 || nextItem == null) {
            throw new ServiceException("该项目已经是最后一个，无法下移");
        }

        // 5. 对后一个项目也加悲观锁（确保两个项目都被锁定）
        nextItem = inspectionItemMapper.selectByIdForUpdate(nextItem.getItemId());

        // 6. 重排序策略：先重新分配所有顺序号，再交换目标项目
        // 核心思路：确保所有顺序号都是连续的，然后直接交换两个项目

        // 第一步：重新分配所有项目的顺序号（1, 2, 3...）
        List<InspectionItem> itemsToReorder = new ArrayList<>();
        for (int i = 0; i < allItems.size(); i++) {
            InspectionItem item = allItems.get(i);
            Integer newOrderNum = i + 1; // 从1开始
            if (!item.getOrderNum().equals(newOrderNum)) {
                item.setOrderNum(newOrderNum);
                itemsToReorder.add(item);
            }
        }

        // 批量更新重新排序的项目
        if (!itemsToReorder.isEmpty()) {
            this.updateBatch(itemsToReorder);
        }

        // 第二步：现在所有顺序号都是连续的，直接交换两个目标项目
        // 重新获取更新后的项目（顺序号已变更）
        Integer currentNewOrderNum = currentIndex + 1; // 当前项目的新顺序号
        Integer nextNewOrderNum = currentIndex + 2; // 后一个项目的新顺序号

        // 直接交换两个项目的顺序号
        currentItem.setOrderNum(nextNewOrderNum);
        nextItem.setOrderNum(currentNewOrderNum);

        // 更新两个项目
        this.updateById(currentItem);
        this.updateById(nextItem);

        return true;
    }

    /**
     * 根据巡检点ID删除所有巡查项目
     *
     * @param pointId 巡检点ID
     * @return 删除数量
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteByPointId(Long pointId) {
        Long tenantId = LoginHelper.getTenantId();
        List<InspectionItem> items = inspectionItemMapper.selectByPointId(pointId, tenantId);

        if (items.isEmpty()) {
            return 0;
        }

        // 批量物理删除
        List<Long> itemIds = items.stream().map(InspectionItem::getItemId).collect(Collectors.toList());
        this.removeByIds(itemIds);

        return itemIds.size();
    }

    /**
     * 重新排序指定巡检点的所有巡查项目
     * 确保顺序号从1开始连续递增
     *
     * @param pointId 巡检点ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reorderItems(Long pointId) {
        Long tenantId = LoginHelper.getTenantId();
        List<InspectionItem> items = inspectionItemMapper.selectByPointId(pointId, tenantId);

        if (items.isEmpty()) {
            return;
        }

        // 按当前顺序号排序
        items.sort(Comparator.comparing(InspectionItem::getOrderNum));

        // 重新分配顺序号（从1开始）
        List<InspectionItem> itemsToUpdate = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            InspectionItem item = items.get(i);
            Integer newOrderNum = i + 1;
            if (!item.getOrderNum().equals(newOrderNum)) {
                item.setOrderNum(newOrderNum);
                itemsToUpdate.add(item);
            }
        }

        // 批量更新需要重新排序的项目
        if (!itemsToUpdate.isEmpty()) {
            this.updateBatch(itemsToUpdate);
        }
    }

    /**
     * 将实体转换为Vo，并填充显示字段
     *
     * @param item 巡查项目实体
     * @return 巡查项目Vo
     */
    private InspectionItemVo convertToVo(InspectionItem item) {
        // 使用MapstructUtils自动映射基础字段
        InspectionItemVo vo = MapstructUtils.convert(item, InspectionItemVo.class);

        // 1. 填充项目类型标签
        vo.setItemTypeLabel(getItemTypeLabel(item.getItemType()));

        // 2. 状态型：反序列化options
        if ("status".equals(item.getItemType()) && item.getOptionsJson() != null) {
            try {
                List<InspectionItemOption> options = JSONUtil.toList(item.getOptionsJson(), InspectionItemOption.class);
                vo.setOptions(options);
            } catch (Exception e) {
                log.error("反序列化options失败: itemId={}, options={}", item.getItemId(), item.getOptionsJson(), e);
                vo.setOptions(new ArrayList<>());
            }
        }

        // 3. 填充配置详情显示
        vo.setConfigDisplay(generateConfigDisplay(item, vo.getOptions()));

        return vo;
    }

    /**
     * 获取项目类型标签（中文）
     *
     * @param itemType 项目类型
     * @return 中文标签
     */
    private String getItemTypeLabel(String itemType) {
        return switch (itemType) {
            case "status" -> "状态型";
            case "numeric" -> "数值型";
            case "text" -> "文本型";
            default -> itemType;
        };
    }

    /**
     * 生成配置详情显示
     *
     * @param item 巡查项目实体
     * @param options 可选项列表（状态型使用）
     * @return 配置详情字符串
     */
    private String generateConfigDisplay(InspectionItem item, List<InspectionItemOption> options) {
        String itemType = item.getItemType();

        if ("status".equals(itemType)) {
            // 状态型：显示"可选项：正常/异常/待修"
            if (options != null && !options.isEmpty()) {
                String optionNames = options.stream()
                    .map(InspectionItemOption::getName)
                    .collect(Collectors.joining("/"));
                return "可选项：" + optionNames;
            }
            return "-";

        } else if ("numeric".equals(itemType)) {
            // 数值型：显示"范围：60.0-80.0℃"
            BigDecimal minValue = item.getMinValue();
            BigDecimal maxValue = item.getMaxValue();
            String unit = item.getUnit() != null ? item.getUnit() : "";

            if (minValue != null && maxValue != null) {
                return String.format("范围：%s-%s%s", minValue, maxValue, unit);
            } else if (minValue != null) {
                return String.format("最小值：%s%s", minValue, unit);
            } else if (maxValue != null) {
                return String.format("最大值：%s%s", maxValue, unit);
            }
            return unit.isEmpty() ? "-" : "单位：" + unit;

        } else {
            // 文本型：显示"-"
            return "-";
        }
    }

}
