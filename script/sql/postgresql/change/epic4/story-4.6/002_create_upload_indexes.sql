-- =============================================
-- Story 4.6: 离线数据存储与同步 - 索引优化
-- 功能：为上传状态相关字段创建索引，提升查询性能
-- 作者：James (Developer Agent)
-- 日期：2025-11-25
-- =============================================

-- 创建上传状态索引（用于查询待上传记录）
CREATE INDEX IF NOT EXISTS idx_record_upload_status
ON inspection_record(upload_status, upload_time)
WHERE upload_status = 'PENDING';

-- 创建上传状态和时间组合索引（用于批量上传查询）
CREATE INDEX IF NOT EXISTS idx_record_upload_time
ON inspection_record(upload_time, upload_status);

-- 创建任务ID和上传状态组合索引（用于按任务查询）
CREATE INDEX IF NOT EXISTS idx_record_task_upload
ON inspection_record(task_id, upload_status);

-- 创建重试次数索引（用于筛选失败重试记录）
CREATE INDEX IF NOT EXISTS idx_record_retry_count
ON inspection_record(retry_count, upload_status)
WHERE upload_status = 'FAILED';
