-- =============================================
-- 为现有周期数据添加测试备注
-- 方便测试 remark 字段的显示
-- =============================================

-- 更新所有现有的周期记录，添加测试备注
UPDATE inspection_cycle
SET remark = '周期备注：' || cycle_name,
    update_time = NOW()
WHERE is_deleted = 0
  AND (remark IS NULL OR remark = '');

-- 查看更新结果
SELECT cycle_id, cycle_name, remark, update_time
FROM inspection_cycle
WHERE is_deleted = 0
ORDER BY cycle_id;
