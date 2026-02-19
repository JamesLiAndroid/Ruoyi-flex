-- =============================================
-- Hotfix: 修复inspection_task表的唯一索引定义
-- 修复原因：索引列中不应包含is_deleted字段
-- 作者: Claude (AI Developer Agent)
-- 日期: 2025-12-14
-- =============================================

-- 1. 删除旧的唯一索引
DROP INDEX IF EXISTS uk_unique_task;

-- 2. 创建正确的部分唯一索引
-- 只约束有效记录（is_deleted=0），已删除记录不参与约束检查
CREATE UNIQUE INDEX uk_unique_task
  ON inspection_task (tenant_id, route_id, task_date)
  WHERE is_deleted = 0;

-- 3. 添加索引注释
COMMENT ON INDEX uk_unique_task IS '任务唯一性约束：同一租户、同一路线、同一天只能有一个有效任务（部分唯一索引，仅约束is_deleted=0的记录）';

-- 4. 验证索引是否创建成功
-- 查看索引定义
SELECT
    schemaname,
    tablename,
    indexname,
    indexdef
FROM pg_indexes
WHERE indexname = 'uk_unique_task';

-- 5. 测试验证（可选）
-- 插入第一条记录（应该成功）
INSERT INTO inspection_task (
  tenant_id, dept_id, route_id, cycle_id, period_id,
  task_date, cycle_snapshot, period_snapshot, status,
  create_time, create_by
) VALUES (
  1, 1001, 9999, 1, 1,
  '2999-12-31',
  '{"test":"data"}',
  '{"test":"data"}',
  'NOT_STARTED',
  NOW(), 1
)
ON CONFLICT DO NOTHING;

-- 插入第二条相同记录（应该失败：违反唯一约束）
-- 取消注释以测试
-- INSERT INTO inspection_task (
--   tenant_id, dept_id, route_id, cycle_id, period_id,
--   task_date, cycle_snapshot, period_snapshot, status,
--   create_time, create_by
-- ) VALUES (
--   1, 1001, 9999, 1, 1,
--   '2999-12-31',
--   '{"test":"data"}',
--   '{"test":"data"}',
--   'NOT_STARTED',
--   NOW(), 1
-- );
-- 预期错误: ERROR: duplicate key value violates unique constraint "uk_unique_task"

-- 逻辑删除第一条记录
UPDATE inspection_task
SET is_deleted = 1, delete_time = NOW()
WHERE tenant_id = 1 AND route_id = 9999 AND task_date = '2999-12-31';

-- 再次插入相同记录（应该成功：旧记录已删除，不参与唯一约束）
INSERT INTO inspection_task (
  tenant_id, dept_id, route_id, cycle_id, period_id,
  task_date, cycle_snapshot, period_snapshot, status,
  create_time, create_by
) VALUES (
  1, 1001, 9999, 1, 1,
  '2999-12-31',
  '{"test":"data"}',
  '{"test":"data"}',
  'NOT_STARTED',
  NOW(), 1
);

-- 清理测试数据
DELETE FROM inspection_task WHERE route_id = 9999;

-- =============================================
-- 说明：
-- 1. 部分唯一索引（Partial Unique Index）的优势：
--    - 只对is_deleted=0的记录生效
--    - 已删除记录(is_deleted=1)不参与约束检查
--    - 可以有多条已删除记录，但只能有一条有效记录
--
-- 2. 逻辑删除的工作原理：
--    - 旧任务：(1, 3, '2025-12-14', is_deleted=1) - 不参与约束
--    - 新任务：(1, 3, '2025-12-14', is_deleted=0) - 参与约束
--    - 覆盖模式：先逻辑删除旧任务，再插入新任务
--
-- 3. 为什么索引列不包含is_deleted？
--    - WHERE子句已经过滤了is_deleted=0的记录
--    - 索引列只需要(tenant_id, route_id, task_date)
--    - 这样设计更简洁，性能更优
-- =============================================
