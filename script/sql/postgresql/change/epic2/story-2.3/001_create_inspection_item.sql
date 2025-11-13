-- =============================================
-- Epic 2 - Story 2.3: 巡查项目管理
-- 创建巡查项目表
-- 作者: James (Developer Agent)
-- 日期: 2025-11-12
-- =============================================

-- 删除表（如果存在）
DROP TABLE IF EXISTS inspection_item;

-- 创建巡查项目表
CREATE TABLE inspection_item (
  -- 业务字段
  item_id BIGSERIAL PRIMARY KEY,
  point_id BIGINT NOT NULL,
  item_name VARCHAR(100) NOT NULL,
  item_type VARCHAR(20) NOT NULL,
  order_num INT NOT NULL,
  default_value VARCHAR(500),
  options TEXT,
  min_value DECIMAL(10, 4),
  max_value DECIMAL(10, 4),
  unit VARCHAR(20),
  decimal_places INT,
  description VARCHAR(200),

  -- 通用字段
  tenant_id BIGINT NOT NULL DEFAULT 1,
  version INT NOT NULL DEFAULT 1,
  create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  create_by BIGINT,
  update_by BIGINT,

  -- 约束
  CONSTRAINT chk_item_type CHECK (item_type IN ('status', 'numeric', 'text'))
);

-- 创建唯一约束：同一租户、同一巡检点内项目名称唯一
ALTER TABLE inspection_item
  ADD CONSTRAINT uk_item_name_point_tenant UNIQUE (point_id, item_name, tenant_id);

-- 创建唯一约束：同一租户、同一巡检点内顺序号唯一
ALTER TABLE inspection_item
  ADD CONSTRAINT uk_order_num_point_tenant UNIQUE (point_id, order_num, tenant_id);

-- 创建索引
CREATE INDEX idx_inspection_item_point_id ON inspection_item(point_id);
CREATE INDEX idx_inspection_item_tenant_id ON inspection_item(tenant_id);
CREATE INDEX idx_inspection_item_order_num ON inspection_item(order_num);

-- 添加外键约束
ALTER TABLE inspection_item
  ADD CONSTRAINT fk_inspection_item_point
  FOREIGN KEY (point_id)
  REFERENCES inspection_point(point_id)
  ON DELETE RESTRICT;

-- 添加表注释
COMMENT ON TABLE inspection_item IS '巡查项目表';

-- 添加列注释
COMMENT ON COLUMN inspection_item.item_id IS '巡查项目ID（主键）';
COMMENT ON COLUMN inspection_item.point_id IS '关联巡检点ID';
COMMENT ON COLUMN inspection_item.item_name IS '项目名称（同一点位内唯一）';
COMMENT ON COLUMN inspection_item.item_type IS '项目类型（status=状态型，numeric=数值型，text=文本型）';
COMMENT ON COLUMN inspection_item.order_num IS '顺序号（决定APP中显示顺序，同一点位内唯一）';
COMMENT ON COLUMN inspection_item.default_value IS '默认值（通用字段）';
COMMENT ON COLUMN inspection_item.options IS '可选项（JSON字符串，状态型使用）';
COMMENT ON COLUMN inspection_item.min_value IS '最小值（数值型使用）';
COMMENT ON COLUMN inspection_item.max_value IS '最大值（数值型使用）';
COMMENT ON COLUMN inspection_item.unit IS '单位（数值型使用）';
COMMENT ON COLUMN inspection_item.decimal_places IS '小数位数（数值型使用，0-4）';
COMMENT ON COLUMN inspection_item.description IS '操作描述（提示巡检员如何操作）';
COMMENT ON COLUMN inspection_item.tenant_id IS '租户ID（多租户隔离）';
COMMENT ON COLUMN inspection_item.version IS '乐观锁版本号（并发控制）';
COMMENT ON COLUMN inspection_item.create_time IS '创建时间';
COMMENT ON COLUMN inspection_item.update_time IS '更新时间';
COMMENT ON COLUMN inspection_item.create_by IS '创建人ID';
COMMENT ON COLUMN inspection_item.update_by IS '更新人ID';
