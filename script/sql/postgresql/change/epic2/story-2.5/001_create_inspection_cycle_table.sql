-- =============================================
-- Epic 2 - Story 2.5: 巡检周期管理
-- 创建巡检周期表
-- 作者: James (Developer Agent)
-- 日期: 2025-11-16
-- =============================================

-- 删除表（如果存在）
DROP TABLE IF EXISTS inspection_cycle;

-- 创建巡检周期表
CREATE TABLE inspection_cycle (
  -- 主键和基本字段
  cycle_id BIGSERIAL PRIMARY KEY,
  cycle_name VARCHAR(100) NOT NULL,
  cycle_type VARCHAR(20) NOT NULL,

  -- 关联字段（JSON存储）
  department_ids TEXT,  -- JSON数组，存储部门ID列表
  route_ids TEXT,        -- JSON数组，存储路线ID列表
  period_id BIGINT,      -- 关联的时段定义ID

  -- 配置字段
  config_json TEXT,     -- JSON字符串存储周期类型特定配置

  -- 日期字段
  effective_date DATE NOT NULL,  -- 生效日期
  expiry_date DATE,      -- 失效日期（可为空，表示永久有效）

  -- 状态字段
  is_enabled SMALLINT NOT NULL DEFAULT 1,  -- 0=禁用 1=启用
  lock_count INT NOT NULL DEFAULT 0,      -- 锁定计数器

  -- 多租户字段
  tenant_id BIGINT NOT NULL DEFAULT 1,

  -- 乐观锁
  version INT NOT NULL DEFAULT 1,

  -- 审计字段
  create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  create_by BIGINT,
  update_by BIGINT,

  -- 软删除字段
  is_deleted SMALLINT NOT NULL DEFAULT 0,
  delete_time TIMESTAMP,
  delete_by BIGINT,

  -- 约束检查
  CONSTRAINT chk_cycle_type CHECK (cycle_type IN ('DAILY', 'WEEKLY', 'MONTHLY', 'YEARLY', 'AD_HOC')),
  CONSTRAINT chk_dates CHECK (expiry_date IS NULL OR expiry_date >= effective_date)
);

-- 创建唯一约束：同一租户内周期名称唯一
CREATE UNIQUE INDEX uk_cycle_name_tenant
  ON inspection_cycle (cycle_name, tenant_id)
  WHERE is_deleted = 0;

-- 创建索引：关联字段
CREATE INDEX idx_cycle_period_id ON inspection_cycle(period_id);
CREATE INDEX idx_cycle_lock_count ON inspection_cycle(lock_count);
CREATE INDEX idx_cycle_tenant_id ON inspection_cycle(tenant_id);
CREATE INDEX idx_cycle_type ON inspection_cycle(cycle_type);
CREATE INDEX idx_cycle_enabled ON inspection_cycle(is_enabled);
CREATE INDEX idx_cycle_effective_date ON inspection_cycle(effective_date);
CREATE INDEX idx_cycle_expiry_date ON inspection_cycle(expiry_date);
CREATE INDEX idx_cycle_deleted ON inspection_cycle(is_deleted);

-- 创建JSONB字段索引（用于高效查询JSON配置）
-- JSONB类型原生支持GIN索引
CREATE INDEX idx_cycle_config_json_gin ON inspection_cycle USING GIN (config_json);

-- 注意：使用逻辑外键而非物理外键
-- period_id 关联 inspection_time_period.period_id
-- 在应用层进行关联查询和数据完整性校验

-- 添加表注释
COMMENT ON TABLE inspection_cycle IS '巡检周期管理表';

-- 添加列注释
COMMENT ON COLUMN inspection_cycle.cycle_id IS '巡检周期ID（主键）';
COMMENT ON COLUMN inspection_cycle.cycle_name IS '周期名称（同一租户内唯一）';
COMMENT ON COLUMN inspection_cycle.cycle_type IS '周期类型（DAILY=每日,WEEKLY=每周,MONTHLY=每月,YEARLY=每年,AD_HOC=临时）';
COMMENT ON COLUMN inspection_cycle.department_ids IS '关联部门ID列表（JSON数组格式）';
COMMENT ON COLUMN inspection_cycle.route_ids IS '关联路线ID列表（JSON数组格式）';
COMMENT ON COLUMN inspection_cycle.period_id IS '关联的时段定义ID（逻辑外键，关联inspection_time_period.period_id）';
COMMENT ON COLUMN inspection_cycle.config_json IS '周期类型特定配置（JSONB格式，根据cycle_type动态变化）';
COMMENT ON COLUMN inspection_cycle.effective_date IS '生效日期（格式：YYYY-MM-DD）';
COMMENT ON COLUMN inspection_cycle.expiry_date IS '失效日期（格式：YYYY-MM-DD，可为空表示永久有效）';
COMMENT ON COLUMN inspection_cycle.is_enabled IS '是否启用（0=禁用，1=启用）';
COMMENT ON COLUMN inspection_cycle.lock_count IS '锁定计数器（记录有多少个任务正在使用该周期配置）';
COMMENT ON COLUMN inspection_cycle.tenant_id IS '租户ID（多租户隔离）';
COMMENT ON COLUMN inspection_cycle.version IS '乐观锁版本号（并发控制）';
COMMENT ON COLUMN inspection_cycle.create_time IS '创建时间';
COMMENT ON COLUMN inspection_cycle.update_time IS '更新时间';
COMMENT ON COLUMN inspection_cycle.create_by IS '创建人ID';
COMMENT ON COLUMN inspection_cycle.update_by IS '更新人ID';
COMMENT ON COLUMN inspection_cycle.is_deleted IS '删除标记（0=未删除，1=已删除）';
COMMENT ON COLUMN inspection_cycle.delete_time IS '删除时间';
COMMENT ON COLUMN inspection_cycle.delete_by IS '删除人ID';

-- 插入测试数据（示例）
INSERT INTO inspection_cycle (
  cycle_name, cycle_type, department_ids, route_ids, period_id,
  config_json, effective_date, is_enabled, tenant_id
) VALUES
(
  '车间日常巡检',
  'WEEKLY',
  '[1,2]',
  '[10,11,12]',
  1,
  '{"type":"WEEKLY","weekdays":[1,2,3,4,5]}',
  '2025-11-16',
  1,
  1
),
(
  '设备月度检查',
  'MONTHLY',
  '[1]',
  '[10]',
  1,
  '{"type":"MONTHLY","days":[1,15,31],"invalidDayStrategy":"LAST_DAY"}',
  '2025-11-16',
  1,
  1
),
(
  '年度安全巡查',
  'YEARLY',
  '[1,2,3]',
  '[10,11,12,13,14]',
  1,
  '{"type":"YEARLY","dates":["01-01","06-01","10-01"],"invalidDayStrategy":"SKIP"}',
  '2025-11-16',
  1,
  1
);
