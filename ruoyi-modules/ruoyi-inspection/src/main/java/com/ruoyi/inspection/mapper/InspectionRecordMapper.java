package com.ruoyi.inspection.mapper;

import com.mybatisflex.core.BaseMapper;
import com.ruoyi.inspection.domain.InspectionRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;

/**
 * 巡检记录 Mapper接口
 *
 * @author James (Developer Agent)
 * @date 2025-11-26
 */
@Mapper
public interface InspectionRecordMapper extends BaseMapper<InspectionRecord> {

    /**
     * 查询巡检记录的最大更新时间
     *
     * @return 最大更新时间
     */
    @Select("SELECT MAX(update_time) FROM inspection_record")
    LocalDateTime selectMaxUpdateTime();

    /**
     * 根据任务ID和点位ID查询巡检记录
     *
     * @param taskId  任务ID
     * @param pointId 点位ID
     * @return 巡检记录
     */
    @Select("SELECT * FROM inspection_record WHERE task_id = #{taskId} AND point_id = #{pointId} LIMIT 1")
    InspectionRecord selectByTaskAndPoint(@Param("taskId") Long taskId, @Param("pointId") Long pointId);

    /**
     * 统计任务下的巡检记录数量
     *
     * @param taskId 任务ID
     * @return 记录数量
     */
    @Select("SELECT COUNT(*) FROM inspection_record WHERE task_id = #{taskId}")
    int countByTaskId(@Param("taskId") Long taskId);

}
