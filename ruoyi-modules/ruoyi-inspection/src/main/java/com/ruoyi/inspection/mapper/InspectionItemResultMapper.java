package com.ruoyi.inspection.mapper;

import com.mybatisflex.core.BaseMapper;
import com.ruoyi.inspection.domain.InspectionItemResult;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 巡查项目结果 Mapper接口
 *
 * @author James (Developer Agent)
 * @date 2025-11-26
 */
@Mapper
public interface InspectionItemResultMapper extends BaseMapper<InspectionItemResult> {

    /**
     * 查询巡查项目结果的最大更新时间
     *
     * @return 最大更新时间
     */
    @Select("SELECT MAX(update_time) FROM inspection_item_result")
    LocalDateTime selectMaxUpdateTime();

    /**
     * 根据记录ID查询所有巡查项目结果
     *
     * @param recordId 记录ID
     * @return 巡查项目结果列表
     */
    @Select("SELECT * FROM inspection_item_result WHERE record_id = #{recordId} ORDER BY create_time")
    List<InspectionItemResult> selectByRecordId(@Param("recordId") Long recordId);

    /**
     * 统计记录下的巡查项目结果数量
     *
     * @param recordId 记录ID
     * @return 结果数量
     */
    @Select("SELECT COUNT(*) FROM inspection_item_result WHERE record_id = #{recordId}")
    int countByRecordId(@Param("recordId") Long recordId);

    /**
     * 删除记录下的所有巡查项目结果
     *
     * @param recordId 记录ID
     * @return 删除的记录数
     */
    @Select("DELETE FROM inspection_item_result WHERE record_id = #{recordId}")
    int deleteByRecordId(@Param("recordId") Long recordId);

}
