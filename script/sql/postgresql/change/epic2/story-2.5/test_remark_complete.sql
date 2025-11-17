-- =============================================
-- 完整测试 remark 字段的 SQL
-- =============================================

-- 1. 确认 remark 列存在
SELECT column_name, data_type, character_maximum_length
FROM information_schema.columns
WHERE table_name = 'inspection_cycle' AND column_name = 'remark';

-- 2. 查看现有数据
SELECT cycle_id, cycle_name, remark, update_time
FROM inspection_cycle
WHERE is_deleted = 0
ORDER BY cycle_id;

-- 3. 更新一条测试数据（请替换 cycle_id 为实际值）
UPDATE inspection_cycle
SET remark = '这是一个测试备注信息-' || NOW()::text,
    update_time = NOW()
WHERE cycle_id = 1  -- 请替换为实际的周期ID
  AND is_deleted = 0;

-- 4. 验证更新结果
SELECT cycle_id, cycle_name, remark, update_time
FROM inspection_cycle
WHERE cycle_id = 1  -- 请替换为实际的周期ID
  AND is_deleted = 0;
