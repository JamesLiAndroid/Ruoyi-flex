-- 测试remark字段是否存在
SELECT column_name, data_type, character_maximum_length
FROM information_schema.columns
WHERE table_name = 'inspection_cycle'
AND column_name = 'remark';

-- 测试更新remark字段
UPDATE inspection_cycle
SET remark = '测试备注'
WHERE cycle_id = (SELECT cycle_id FROM inspection_cycle LIMIT 1);

-- 查看更新结果
SELECT cycle_id, cycle_name, remark
FROM inspection_cycle
WHERE cycle_id = (SELECT cycle_id FROM inspection_cycle LIMIT 1);
