-- =============================================
-- Story 4.5: 备注功能与跳检处理 - 创建索引
-- 功能：为inspection_record表的跳检字段创建索引
-- 作者：Claude Code
-- 日期：2025-11-25
-- =============================================

-- 创建状态字段索引（用于筛选待巡检/已完成/已跳检记录）
CREATE INDEX IF NOT EXISTS idx_record_status
ON inspection_record(status);

-- 创建跳检原因索引（用于统计不同跳检原因的数量）
CREATE INDEX IF NOT EXISTS idx_record_skip_reason
ON inspection_record(skip_reason)
WHERE skip_reason IS NOT NULL;

-- 创建跳检时间索引（用于按时间查询跳检记录）
CREATE INDEX IF NOT EXISTS idx_record_skip_time
ON inspection_record(skip_time)
WHERE skip_time IS NOT NULL;

-- 创建组合索引（任务ID + 状态，用于查询任务的跳检统计）
CREATE INDEX IF NOT EXISTS idx_record_task_status
ON inspection_record(task_id, status);

-- 添加索引注释
COMMENT ON INDEX idx_record_status IS '巡检记录状态索引';
COMMENT ON INDEX idx_record_skip_reason IS '跳检原因索引（部分索引）';
COMMENT ON INDEX idx_record_skip_time IS '跳检时间索引（部分索引）';
COMMENT ON INDEX idx_record_task_status IS '任务ID和状态组合索引';
