-- =============================================
-- Story 4.6: 离线数据存储与同步 - 数据库变更
-- 功能：为inspection_record表添加上传状态相关字段
-- 作者：James (Developer Agent)
-- 日期：2025-11-25
-- =============================================

-- 添加上传状态相关字段
ALTER TABLE inspection_record
ADD COLUMN IF NOT EXISTS upload_status VARCHAR(20) DEFAULT 'PENDING' CHECK (upload_status IN ('PENDING', 'UPLOADED', 'FAILED')),
ADD COLUMN IF NOT EXISTS upload_time TIMESTAMP,
ADD COLUMN IF NOT EXISTS upload_error TEXT,
ADD COLUMN IF NOT EXISTS retry_count INTEGER DEFAULT 0;

-- 添加字段注释
COMMENT ON COLUMN inspection_record.upload_status IS '上传状态：PENDING=待上传，UPLOADED=已上传，FAILED=上传失败';
COMMENT ON COLUMN inspection_record.upload_time IS '上传成功时间';
COMMENT ON COLUMN inspection_record.upload_error IS '上传失败错误信息';
COMMENT ON COLUMN inspection_record.retry_count IS '上传重试次数';

-- 更新已有记录的上传状态为已上传
UPDATE inspection_record
SET upload_status = 'UPLOADED'
WHERE upload_status IS NULL OR upload_status = '';
