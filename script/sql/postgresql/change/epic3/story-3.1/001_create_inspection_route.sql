-- =============================================
-- Epic 3 - Story 3.1: 巡检路线基本信息管理
-- 创建巡检路线表和索引
-- 作者: James (Developer Agent)
-- 日期: 2025-11-18
-- =============================================

-- 删除表（如果存在）
DROP TABLE IF EXISTS inspection_route_point;
DROP TABLE IF EXISTS inspection_route;

-- 创建巡检路线表
CREATE TABLE inspection_route (
  -- 业务字段
  route_id BIGSERIAL PRIMARY KEY,
  route_name VARCHAR(100) NOT NULL,
  route_code VARCHAR(50) NOT NULL,
  dept_id BIGINT NOT NULL,
  route_category VARCHAR(20),
  cycle_id BIGINT,
  period_id BIGINT,
  is_enabled SMALLINT DEFAULT 1,
  lock_count INT DEFAULT 0,
  remark VARCHAR(500),

  -- 通用字段
  tenant_id BIGINT NOT NULL DEFAULT 1,
  version INT DEFAULT 1,
  is_deleted SMALLINT DEFAULT 0,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  create_by BIGINT,
  update_by BIGINT,
  delete_time TIMESTAMP,
  delete_by BIGINT
);

-- 创建唯一索引
ALTER TABLE inspection_route
  ADD CONSTRAINT uk_route_name_tenant UNIQUE (tenant_id, route_name, is_deleted);

ALTER TABLE inspection_route
  ADD CONSTRAINT uk_route_code_tenant UNIQUE (tenant_id, route_code, is_deleted);

-- 创建普通索引
CREATE INDEX idx_route_dept_id ON inspection_route(dept_id);
CREATE INDEX idx_route_cycle_id ON inspection_route(cycle_id);
CREATE INDEX idx_route_period_id ON inspection_route(period_id);
CREATE INDEX idx_route_tenant_id ON inspection_route(tenant_id);
CREATE INDEX idx_route_lock_count ON inspection_route(lock_count);

-- 路线点位关联表(逻辑删除)
CREATE TABLE inspection_route_point (
  route_point_id BIGSERIAL PRIMARY KEY,
  route_id BIGINT NOT NULL,
  point_id BIGINT NOT NULL,
  order_num INT NOT NULL,
  is_photo_required BOOLEAN DEFAULT FALSE,
  tenant_id BIGINT NOT NULL DEFAULT 1,
  version INT DEFAULT 1,
  deleted SMALLINT DEFAULT 0,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  create_by BIGINT,
  update_by BIGINT,

  -- 唯一索引
  CONSTRAINT uk_route_point UNIQUE (route_id, point_id, deleted),
  CONSTRAINT uk_route_order_num UNIQUE (route_id, order_num, deleted) DEFERRABLE INITIALLY DEFERRED
);

-- 创建普通索引
CREATE INDEX idx_route_point_route_id ON inspection_route_point(route_id);
CREATE INDEX idx_route_point_point_id ON inspection_route_point(point_id);
CREATE INDEX idx_route_point_tenant_id ON inspection_route_point(tenant_id);
CREATE INDEX idx_route_point_deleted ON inspection_route_point(deleted);

-- 添加外键约束
ALTER TABLE inspection_route
  ADD CONSTRAINT fk_route_cycle FOREIGN KEY (cycle_id)
    REFERENCES inspection_cycle(cycle_id) ON DELETE SET NULL;

ALTER TABLE inspection_route
  ADD CONSTRAINT fk_route_period FOREIGN KEY (period_id)
    REFERENCES inspection_time_period(period_id) ON DELETE SET NULL;

ALTER TABLE inspection_route_point
  ADD CONSTRAINT fk_route_point_route FOREIGN KEY (route_id)
    REFERENCES inspection_route(route_id) ON DELETE CASCADE;

ALTER TABLE inspection_route_point
  ADD CONSTRAINT fk_route_point_point FOREIGN KEY (point_id)
    REFERENCES inspection_point(point_id) ON DELETE CASCADE;
