-- =============================================
-- Epic 2 - Story 2.5: 添加备注字段
-- 为巡检周期表添加remark备注字段
-- 作者: Claude
-- 日期: 2025-11-17
-- =============================================

-- 添加备注字段
ALTER TABLE inspection_cycle ADD COLUMN IF NOT EXISTS remark VARCHAR(500);

-- 添加列注释
COMMENT ON COLUMN inspection_cycle.remark IS '备注信息';
