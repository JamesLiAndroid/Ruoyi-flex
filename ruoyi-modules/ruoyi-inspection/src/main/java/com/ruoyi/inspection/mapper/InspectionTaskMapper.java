package com.ruoyi.inspection.mapper;

import com.mybatisflex.core.BaseMapper;
import com.mybatisflex.core.paginate.Page;
import com.ruoyi.inspection.domain.bo.InspectionTaskBo;
import com.ruoyi.inspection.domain.vo.InspectionTaskDetailVo;
import com.ruoyi.inspection.domain.vo.InspectionTaskVo;
import com.ruoyi.inspection.domain.vo.TaskItemVo;
import com.ruoyi.inspection.domain.vo.TaskPointVo;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import com.ruoyi.inspection.domain.InspectionTask;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

/**
 * 巡检任务Mapper接口
 *
 * @author James (Developer Agent)
 * @date 2025-11-21
 */
@Mapper
public interface InspectionTaskMapper extends BaseMapper<InspectionTask> {

    // ==================== Story 3.6 新增方法 ====================

    /**
     * 分页查询任务列表（包含关联信息）
     *
     * @param bo 查询参数
     * @return 任务列表
     */
    List<InspectionTaskVo> selectTaskPage(@Param("bo") InspectionTaskBo bo);

    /**
     * 查询任务详情（包含关联信息）
     *
     * @param taskId 任务ID
     * @return 任务详情
     */
    InspectionTaskDetailVo selectTaskDetailById(@Param("taskId") Long taskId);

    /**
     * 查询任务的巡检点列表
     *
     * @param taskId 任务ID
     * @return 巡检点列表
     */
    List<TaskPointVo> selectTaskPoints(@Param("taskId") Long taskId);

    /**
     * 查询指定巡检点的巡查项目列表
     *
     * @param pointId 巡检点ID
     * @return 巡查项目列表
     */
    List<TaskItemVo> selectItemsByPointId(@Param("pointId") Long pointId);

    // ==================== Story 3.4 已有方法 ====================

    /**
     * 查询已存在任务的关键字（route_id + '_' + task_date）
     *
     * @param routeIds 路线ID列表
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 关键字列表
     */
    List<String> selectExistingTaskKeys(@Param("routeIds") List<Long> routeIds,
                                         @Param("startDate") LocalDate startDate,
                                         @Param("endDate") LocalDate endDate);

    /**
     * 批量删除已存在任务（覆盖模式使用）
     *
     * @param keys 任务关键字列表
     * @return 删除数量
     */
    int batchDeleteByKeys(@Param("keys") List<String> keys);

    /**
     * 批量插入任务
     *
     * @param tasks 任务列表
     * @return 插入数量
     */
    int batchInsertTasks(@Param("tasks") List<InspectionTask> tasks);

    /**
     * 检查任务是否进行中（避免覆盖）
     *
     * @param routeId 路线ID
     * @param taskDate 任务日期
     * @return 是否进行中
     */
    boolean isTaskInProgress(@Param("routeId") Long routeId, @Param("taskDate") LocalDate taskDate);

    /**
     * 查询指定路线的任务数量
     *
     * @param routeId 路线ID
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 任务数量
     */
    int countTasksByRouteAndDateRange(@Param("routeId") Long routeId,
                                       @Param("startDate") LocalDate startDate,
                                       @Param("endDate") LocalDate endDate);

    /**
     * 统计指定路线在日期范围内已存在的任务数量
     *
     * @param routeId 路线ID
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 已存在任务数量
     */
    int countExistingTasks(@Param("routeId") Long routeId,
                           @Param("startDate") LocalDate startDate,
                           @Param("endDate") LocalDate endDate);

    /**
     * 查询巡检任务的最大更新时间
     *
     * @return 最大更新时间
     */
    @Select("SELECT MAX(update_time) FROM inspection_task WHERE is_deleted = 0")
    Date selectMaxUpdateTime();
}
