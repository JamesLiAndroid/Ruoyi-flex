-- =============================================
-- Epic 2 - Story 2.3: 巡查项目管理
-- 修改唯一约束为延迟检查（DEFERRABLE）
-- 作者: James (Developer Agent)
-- 日期: 2025-11-13
-- =============================================

-- 删除现有的唯一约束
ALTER TABLE inspection_item DROP CONSTRAINT IF EXISTS uk_order_num_point_tenant;

-- 重新创建约束，设置为延迟检查（INITIALLY DEFERRED）
-- 这样约束会在事务提交时才检查，而不是每次UPDATE时检查
ALTER TABLE inspection_item
ADD CONSTRAINT uk_order_num_point_tenant
UNIQUE (point_id, order_num, tenant_id)
DEFERRABLE INITIALLY DEFERRED;

-- 添加注释
COMMENT ON CONSTRAINT uk_order_num_point_tenant ON inspection_item IS '同一租户、同一巡检点内顺序号唯一（延迟检查）';