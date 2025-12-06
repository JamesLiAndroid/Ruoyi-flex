-- =============================================
-- Story 4.5: 备注功能与跳检处理 - 数据库变更
-- 功能：为inspection_record表添加跳检相关字段
-- 作者：Claude Code
-- 日期：2025-11-25
-- =============================================

-- 添加跳检相关字段
ALTER TABLE inspection_record
ADD COLUMN IF NOT EXISTS status VARCHAR(20) DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'COMPLETED', 'SKIPPED')),
ADD COLUMN IF NOT EXISTS skip_reason VARCHAR(500),
ADD COLUMN IF NOT EXISTS skip_remark TEXT,
ADD COLUMN IF NOT EXISTS skip_time TIMESTAMP;

-- 添加字段注释
COMMENT ON COLUMN inspection_record.status IS '巡检状态：PENDING=待巡检，COMPLETED=已完成，SKIPPED=已跳检';
COMMENT ON COLUMN inspection_record.skip_reason IS '跳检原因（预设值：DEVICE_UNREACHABLE=设备不可达，DEVICE_MAINTENANCE=设备停机检修，DEVICE_REMOVED=设备已拆除，NFC_DAMAGED=NFC卡损坏或丢失，OTHER=其他原因）';
COMMENT ON COLUMN inspection_record.skip_remark IS '跳检备注说明（最长1000字符）';
COMMENT ON COLUMN inspection_record.skip_time IS '跳检操作时间';

-- 更新已存在记录的状态（将已有记录设为COMPLETED）
UPDATE inspection_record
SET status = 'COMPLETED'
WHERE status IS NULL AND inspection_time IS NOT NULL;
