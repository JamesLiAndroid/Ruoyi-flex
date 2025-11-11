-- =============================================
-- Epic 2 - Story 2.1: 巡检点基本信息管理
-- 创建巡检点位表
-- 作者: James (Developer Agent)
-- 日期: 2025-11-10
-- =============================================

-- 删除表（如果存在）
DROP TABLE IF EXISTS inspection_point;

-- 创建巡检点位表
CREATE TABLE inspection_point (
  -- 业务字段
  point_id BIGSERIAL PRIMARY KEY,
  point_code VARCHAR(50) NOT NULL,
  point_name VARCHAR(100) NOT NULL,
  card_id VARCHAR(50) NOT NULL,
  card_code VARCHAR(50),
  longitude DECIMAL(10,6),
  latitude DECIMAL(10,6),
  dept_id BIGINT NOT NULL,
  region VARCHAR(100),
  location VARCHAR(200),
  remark VARCHAR(500),
  lock_count INT NOT NULL DEFAULT 0,
  status SMALLINT NOT NULL DEFAULT 0,

  -- 通用字段
  tenant_id BIGINT NOT NULL DEFAULT 1,
  version INT NOT NULL DEFAULT 1,
  del_flag SMALLINT NOT NULL DEFAULT 0,
  create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  create_by BIGINT,
  update_by BIGINT
);

-- 创建唯一约束
ALTER TABLE inspection_point
  ADD CONSTRAINT uk_card_id_tenant UNIQUE (card_id, tenant_id);

ALTER TABLE inspection_point
  ADD CONSTRAINT uk_point_code_tenant_dept UNIQUE (point_code, tenant_id, dept_id);

-- 创建索引
CREATE INDEX idx_inspection_point_dept_id ON inspection_point(dept_id);
CREATE INDEX idx_inspection_point_tenant_id ON inspection_point(tenant_id);
CREATE INDEX idx_inspection_point_point_code ON inspection_point(point_code);
CREATE INDEX idx_inspection_point_status ON inspection_point(status);
CREATE INDEX idx_inspection_point_create_time ON inspection_point(create_time DESC);

-- 添加表注释
COMMENT ON TABLE inspection_point IS '巡检点位表';

-- 添加列注释
COMMENT ON COLUMN inspection_point.point_id IS '点位ID（主键）';
COMMENT ON COLUMN inspection_point.point_code IS '点位编号（同一租户、同一部门内唯一）';
COMMENT ON COLUMN inspection_point.point_name IS '点位名称';
COMMENT ON COLUMN inspection_point.card_id IS '卡ID（同一租户内唯一，用于NFC签到）';
COMMENT ON COLUMN inspection_point.card_code IS '卡编号（可选）';
COMMENT ON COLUMN inspection_point.longitude IS '经度（WGS84坐标系，范围:-180.0~180.0）';
COMMENT ON COLUMN inspection_point.latitude IS '纬度（WGS84坐标系，范围:-90.0~90.0）';
COMMENT ON COLUMN inspection_point.dept_id IS '所属部门ID';
COMMENT ON COLUMN inspection_point.region IS '所在区域';
COMMENT ON COLUMN inspection_point.location IS '安装位置';
COMMENT ON COLUMN inspection_point.remark IS '备注信息';
COMMENT ON COLUMN inspection_point.lock_count IS '配置锁定计数（有未完成任务时 > 0，锁定不可修改）';
COMMENT ON COLUMN inspection_point.status IS '状态（0=正常 1=停用）';
COMMENT ON COLUMN inspection_point.tenant_id IS '租户ID（多租户隔离）';
COMMENT ON COLUMN inspection_point.version IS '乐观锁版本号（并发控制）';
COMMENT ON COLUMN inspection_point.del_flag IS '删除标志（0=未删除 1=已删除）';
COMMENT ON COLUMN inspection_point.create_time IS '创建时间';
COMMENT ON COLUMN inspection_point.update_time IS '更新时间';
COMMENT ON COLUMN inspection_point.create_by IS '创建人ID';
COMMENT ON COLUMN inspection_point.update_by IS '更新人ID';
