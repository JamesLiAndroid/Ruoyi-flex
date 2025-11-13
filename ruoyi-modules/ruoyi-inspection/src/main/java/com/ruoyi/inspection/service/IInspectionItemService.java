package com.ruoyi.inspection.service;

import com.ruoyi.common.orm.core.service.IBaseService;
import com.ruoyi.inspection.domain.InspectionItem;
import com.ruoyi.inspection.domain.bo.InspectionItemBo;
import com.ruoyi.inspection.domain.vo.InspectionItemVo;

import java.util.List;

/**
 * 巡查项目Service接口
 *
 * @author James (Developer Agent)
 * @date 2025-11-12
 */
public interface IInspectionItemService extends IBaseService<InspectionItem> {

    /**
     * 查询巡检点的所有巡查项目（按顺序号排序）
     *
     * @param pointId 巡检点ID
     * @return 巡查项目列表
     */
    List<InspectionItemVo> listByPointId(Long pointId);

    /**
     * 根据ID查询巡查项目详情
     *
     * @param itemId 项目ID
     * @return 巡查项目详情
     */
    InspectionItemVo getItemDetail(Long itemId);

    /**
     * 创建巡查项目
     * <p>执行以下操作：
     * <ul>
     *   <li>校验项目名称唯一性（同一巡检点内）</li>
     *   <li>校验顺序号唯一性（同一巡检点内）</li>
     *   <li>根据项目类型执行不同校验：
     *     <ul>
     *       <li>状态型：校验可选项（2-10个，名称不重复，默认值必须在可选项中）</li>
     *       <li>数值型：校验数值范围（最小值 < 最大值，默认值在范围内）</li>
     *       <li>文本型：无额外校验</li>
     *     </ul>
     *   </li>
     *   <li>如果未提供顺序号，自动生成（最大顺序号+1）</li>
     *   <li>状态型：将options列表序列化为JSON字符串存储</li>
     * </ul>
     *
     * @param bo 巡查项目业务对象
     * @return 创建成功的项目ID
     */
    Long createItem(InspectionItemBo bo);

    /**
     * 更新巡查项目
     * <p>执行以下操作：
     * <ul>
     *   <li>检查项目是否存在</li>
     *   <li>使用乐观锁（version 字段）防止并发冲突</li>
     *   <li>校验项目名称唯一性（排除自身）</li>
     *   <li>校验顺序号唯一性（排除自身）</li>
     *   <li>根据项目类型执行不同校验（同创建）</li>
     *   <li>状态型：更新options的JSON存储</li>
     * </ul>
     *
     * @param bo 巡查项目业务对象
     * @return 更新成功返回true
     */
    boolean updateItem(InspectionItemBo bo);

    /**
     * 批量删除巡查项目
     * <p>物理删除（非软删除）
     *
     * @param itemIds 项目ID数组
     * @return 删除成功返回true
     */
    boolean deleteItems(Long[] itemIds);

    /**
     * 上移巡查项目
     * <p>与前一个项目交换顺序号
     *
     * @param itemId 项目ID
     * @return 移动成功返回true
     */
    boolean moveUp(Long itemId);

    /**
     * 下移巡查项目
     * <p>与后一个项目交换顺序号
     *
     * @param itemId 项目ID
     * @return 移动成功返回true
     */
    boolean moveDown(Long itemId);

    /**
     * 根据巡检点ID删除所有巡查项目
     * <p>级联删除时使用（供巡检点删除时调用）
     *
     * @param pointId 巡检点ID
     * @return 删除数量
     */
    int deleteByPointId(Long pointId);

    /**
     * 重新排序指定巡检点的所有巡查项目
     * 确保顺序号从1开始连续递增
     *
     * @param pointId 巡检点ID
     */
    void reorderItems(Long pointId);

}
