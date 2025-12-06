package com.ruoyi.inspection.service;

import com.ruoyi.common.orm.core.service.IBaseService;
import com.ruoyi.inspection.domain.InspectionItemResult;
import com.ruoyi.inspection.domain.bo.InspectionItemResultBo;
import com.ruoyi.inspection.domain.vo.InspectionItemResultVo;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 巡查项目结果Service接口
 *
 * @author James (Developer Agent)
 * @date 2025-11-26
 */
public interface IInspectionItemResultService extends IBaseService<InspectionItemResult> {

    /**
     * 批量保存巡查项目结果
     * <p>执行以下操作：
     * <ul>
     *   <li>校验记录是否存在</li>
     *   <li>校验项目ID是否有效</li>
     *   <li>校验填写值是否符合项目类型要求</li>
     *   <li>批量插入或更新结果</li>
     * </ul>
     *
     * @param recordId 记录ID
     * @param boList   巡查项目结果列表
     * @return 保存成功返回true
     */
    boolean batchSaveResults(Long recordId, List<InspectionItemResultBo> boList);

    /**
     * 保存单个巡查项目结果
     *
     * @param bo 巡查项目结果业务对象
     * @return 保存成功的结果ID
     */
    Long saveResult(InspectionItemResultBo bo);

    /**
     * 根据记录ID查询所有巡查项目结果
     *
     * @param recordId 记录ID
     * @return 巡查项目结果列表
     */
    List<InspectionItemResultVo> listByRecordId(Long recordId);

    /**
     * 查询巡查项目结果的最大更新时间
     * <p>用于移动端数据同步
     *
     * @return 最大更新时间
     */
    LocalDateTime getMaxUpdateTime();

    /**
     * 统计记录下的巡查项目结果数量
     *
     * @param recordId 记录ID
     * @return 结果数量
     */
    int countByRecordId(Long recordId);

    /**
     * 删除记录下的所有巡查项目结果
     * <p>级联删除时使用
     *
     * @param recordId 记录ID
     * @return 删除数量
     */
    int deleteByRecordId(Long recordId);

    /**
     * 批量查询巡查项目结果
     * <p>用于移动端数据同步
     *
     * @param lastSyncTime 上次同步时间
     * @return 巡查项目结果列表
     */
    List<InspectionItemResultVo> listByLastSyncTime(LocalDateTime lastSyncTime);
}
