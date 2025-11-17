-- =============================================
-- Epic 2 - Story 2.5: 修复巡检周期表结构
-- 修改关联关系：部门→路线→周期，时段也在路线中关联
-- 周期表只保留周期基本信息，不关联部门、路线、时段
-- 修复config_json字段类型为TEXT
-- 作者: James (Developer Agent)
-- 日期: 2025-11-16
-- =============================================

-- 删除不需要的字段
ALTER TABLE inspection_cycle DROP COLUMN IF EXISTS department_ids;
ALTER TABLE inspection_cycle DROP COLUMN IF EXISTS route_ids;
ALTER TABLE inspection_cycle DROP COLUMN IF EXISTS period_id;

-- 删除GIN索引（因为GIN索引只适用于JSONB类型）
DROP INDEX IF EXISTS idx_cycle_config_json_gin;

-- 修改config_json字段类型从JSONB改为TEXT
ALTER TABLE inspection_cycle ALTER COLUMN config_json TYPE TEXT;

-- 验证修改结果
SELECT
    column_name,
    data_type,
    is_nullable
FROM information_schema.columns
WHERE table_name = 'inspection_cycle'
ORDER BY ordinal_position;
