-- =============================================
-- Epic 3 - Story 3.4: 手动任务生成
-- 创建巡检任务表和索引
-- 作者: James (Developer Agent)
-- 日期: 2025-11-21
-- =============================================

-- 删除表（如果存在）
DROP TABLE IF EXISTS inspection_task CASCADE;

-- 创建巡检任务表
CREATE TABLE inspection_task (
  -- 主键和基本字段
  task_id BIGSERIAL PRIMARY KEY,

  -- 关联字段
  tenant_id BIGINT NOT NULL DEFAULT 1,
  dept_id BIGINT NOT NULL,
  route_id BIGINT NOT NULL,
  cycle_id BIGINT NOT NULL,
  period_id BIGINT NOT NULL,

  -- 任务日期
  task_date DATE NOT NULL,

  -- 配置快照（JSONB格式）
  cycle_snapshot JSONB NOT NULL,
  period_snapshot JSONB NOT NULL,

  -- 任务状态
  status VARCHAR(20) DEFAULT 'NOT_STARTED' NOT NULL,

  -- 多租户字段
  -- tenant_id 已定义在上方

  -- 乐观锁
  version INT DEFAULT 1 NOT NULL,

  -- 审计字段
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
  update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
  create_by BIGINT,
  update_by BIGINT,

  -- 软删除字段
  is_deleted SMALLINT DEFAULT 0 NOT NULL,
  delete_time TIMESTAMP,
  delete_by BIGINT,

  -- 约束检查
  CONSTRAINT chk_task_status CHECK (status IN ('NOT_STARTED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED'))
);

-- 创建唯一索引：防止重复生成（租户+路线+日期+未删除）
-- 这将防止同一路线在同一天生成多个任务
CREATE UNIQUE INDEX uk_unique_task
  ON inspection_task (tenant_id, route_id, task_date, is_deleted)
  WHERE is_deleted = 0;

-- 创建普通索引：查询优化
CREATE INDEX idx_task_tenant_id ON inspection_task(tenant_id);
CREATE INDEX idx_task_dept_id ON inspection_task(dept_id);
CREATE INDEX idx_task_route_id ON inspection_task(route_id);
CREATE INDEX idx_task_cycle_id ON inspection_task(cycle_id);
CREATE INDEX idx_task_period_id ON inspection_task(period_id);
CREATE INDEX idx_task_date ON inspection_task(task_date);
CREATE INDEX idx_task_status ON inspection_task(status);
CREATE INDEX idx_task_create_time ON inspection_task(create_time);
CREATE INDEX idx_task_is_deleted ON inspection_task(is_deleted);

-- 注意：使用逻辑外键而非物理外键
-- route_id 关联 inspection_route.route_id
-- cycle_id 关联 inspection_cycle.cycle_id
-- period_id 关联 inspection_time_period.period_id
-- 在应用层进行关联查询和数据完整性校验

-- 添加外键约束（逻辑外键，不强制物理外键）
-- ALTER TABLE inspection_task
--   ADD CONSTRAINT fk_task_route FOREIGN KEY (route_id)
--     REFERENCES inspection_route(route_id) ON DELETE RESTRICT;
--
-- ALTER TABLE inspection_task
--   ADD CONSTRAINT fk_task_cycle FOREIGN KEY (cycle_id)
--     REFERENCES inspection_cycle(cycle_id) ON DELETE RESTRICT;
--
-- ALTER TABLE inspection_task
--   ADD CONSTRAINT fk_task_period FOREIGN KEY (period_id)
--     REFERENCES inspection_time_period(period_id) ON DELETE RESTRICT;

-- 添加表注释
COMMENT ON TABLE inspection_task IS '巡检任务表';

-- 添加列注释
COMMENT ON COLUMN inspection_task.task_id IS '任务ID（主键）';
COMMENT ON COLUMN inspection_task.tenant_id IS '租户ID（多租户隔离）';
COMMENT ON COLUMN inspection_task.dept_id IS '所属部门ID';
COMMENT ON COLUMN inspection_task.route_id IS '关联路线ID（逻辑外键，关联inspection_route.route_id）';
COMMENT ON COLUMN inspection_task.cycle_id IS '关联周期ID（逻辑外键，关联inspection_cycle.cycle_id）';
COMMENT ON COLUMN inspection_task.period_id IS '关联时段ID（逻辑外键，关联inspection_time_period.period_id）';
COMMENT ON COLUMN inspection_task.task_date IS '任务日期（YYYY-MM-DD）';
COMMENT ON COLUMN inspection_task.cycle_snapshot IS '周期配置快照（JSONB格式，包含周期类型、配置等）';
COMMENT ON COLUMN inspection_task.period_snapshot IS '时段配置快照（JSONB格式，包含时段名称、时段信息等）';
COMMENT ON COLUMN inspection_task.status IS '任务状态（NOT_STARTED=未开始, IN_PROGRESS=进行中, COMPLETED=已完成, CANCELLED=已取消）';
COMMENT ON COLUMN inspection_task.version IS '乐观锁版本号（并发控制）';
COMMENT ON COLUMN inspection_task.create_time IS '创建时间';
COMMENT ON COLUMN inspection_task.update_time IS '更新时间';
COMMENT ON COLUMN inspection_task.create_by IS '创建人ID';
COMMENT ON COLUMN inspection_task.update_by IS '更新人ID';
COMMENT ON COLUMN inspection_task.is_deleted IS '删除标记（0=未删除，1=已删除）';
COMMENT ON COLUMN inspection_task.delete_time IS '删除时间';
COMMENT ON COLUMN inspection_task.delete_by IS '删除人ID';

-- 插入测试数据（示例）
INSERT INTO inspection_task (
  tenant_id, dept_id, route_id, cycle_id, period_id,
  task_date, cycle_snapshot, period_snapshot, status
) VALUES
(
  1,
  1001,
  2001,
  3001,
  4001,
  '2025-11-21',
  '{"cycleType":"DAILY","configJson":"{}","cycleName":"每日巡检周期","effectiveDate":"2025-11-01","expiryDate":null}',
  '{"periodName":"工作时段","periodInfoJson":"{\"startTime\":\"08:00\",\"endTime\":\"18:00\"}"}',
  'NOT_STARTED'
),
(
  1,
  1001,
  2001,
  3001,
  4001,
  '2025-11-22',
  '{"cycleType":"DAILY","configJson":"{}","cycleName":"每日巡检周期","effectiveDate":"2025-11-01","expiryDate":null}',
  '{"periodName":"工作时段","periodInfoJson":"{\"startTime\":\"08:00\",\"endTime\":\"18:00\"}"}',
  'NOT_STARTED'
);

-- 验证插入结果
-- SELECT COUNT(*) FROM inspection_task WHERE is_deleted = 0;
