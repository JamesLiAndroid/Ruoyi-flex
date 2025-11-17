-- =============================================
-- Epic 2 - Story 2.5: 简化软删除字段
-- 删除 delete_time 和 delete_by 字段
-- 软删除时使用 update_by 和 update_time 记录删除信息
-- 作者: Claude
-- 日期: 2025-11-17
-- =============================================

-- 删除 delete_time 和 delete_by 字段
ALTER TABLE inspection_cycle DROP COLUMN IF EXISTS delete_time;
ALTER TABLE inspection_cycle DROP COLUMN IF EXISTS delete_by;

-- 验证修改结果
SELECT column_name, data_type
FROM information_schema.columns
WHERE table_name = 'inspection_cycle'
ORDER BY ordinal_position;
