-- =============================================
-- Epic 2 - Story 2.4: 时段定义管理
-- 创建时段定义和时段信息表
-- 作者: James (Developer Agent)
-- 日期: 2025-11-13
-- =============================================

-- 删除表（如果存在）
DROP TABLE IF EXISTS inspection_time_slot;
DROP TABLE IF EXISTS inspection_time_period;

-- 创建时段定义表
CREATE TABLE inspection_time_period (
    -- 主键
    period_id BIGSERIAL PRIMARY KEY,

    -- 业务字段
    period_name VARCHAR(100) NOT NULL,
    period_category VARCHAR(50) NOT NULL,
    remark VARCHAR(500),

    -- 多租户字段
    tenant_id BIGINT NOT NULL DEFAULT 1,

    -- 乐观锁字段
    version INT NOT NULL DEFAULT 1,

    -- 通用字段
    deleted SMALLINT DEFAULT 0 NOT NULL,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    create_by BIGINT,
    update_by BIGINT
);

-- 创建时段信息表
CREATE TABLE inspection_time_slot (
    -- 主键
    slot_id BIGSERIAL PRIMARY KEY,

    -- 业务字段
    period_id BIGINT NOT NULL,
    start_time VARCHAR(5) NOT NULL,
    end_time VARCHAR(5) NOT NULL,
    order_num INT NOT NULL DEFAULT 0,
    is_cross_day SMALLINT DEFAULT 0 NOT NULL,

    -- 多租户字段
    tenant_id BIGINT NOT NULL DEFAULT 1,

    -- 乐观锁字段
    version INT NOT NULL DEFAULT 1,

    -- 通用字段
    deleted SMALLINT DEFAULT 0 NOT NULL,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    create_by BIGINT,
    update_by BIGINT,

    -- 约束检查
    CONSTRAINT chk_slot_cross_day CHECK (is_cross_day IN (0, 1))
);

-- 添加表注释
COMMENT ON TABLE inspection_time_period IS '时段定义表';
COMMENT ON COLUMN inspection_time_period.period_id IS '时段定义ID（主键）';
COMMENT ON COLUMN inspection_time_period.period_name IS '时段名称';
COMMENT ON COLUMN inspection_time_period.period_category IS '时段类别（数据字典）';
COMMENT ON COLUMN inspection_time_period.remark IS '备注';
COMMENT ON COLUMN inspection_time_period.tenant_id IS '租户ID（多租户隔离）';
COMMENT ON COLUMN inspection_time_period.version IS '版本号（乐观锁，MyBatis-Flex @Version）';
COMMENT ON COLUMN inspection_time_period.deleted IS '删除标记（0=未删除 1=已删除）';

COMMENT ON TABLE inspection_time_slot IS '时段信息表';
COMMENT ON COLUMN inspection_time_slot.slot_id IS '时段信息ID（主键）';
COMMENT ON COLUMN inspection_time_slot.period_id IS '所属时段定义ID（逻辑外键）';
COMMENT ON COLUMN inspection_time_slot.start_time IS '开始时间（HH:mm格式）';
COMMENT ON COLUMN inspection_time_slot.end_time IS '结束时间（HH:mm格式）';
COMMENT ON COLUMN inspection_time_slot.order_num IS '顺序号（同一时段定义内唯一）';
COMMENT ON COLUMN inspection_time_slot.is_cross_day IS '是否跨天（0=不跨天 1=跨天，如：22:00-次日06:00）';
COMMENT ON COLUMN inspection_time_slot.tenant_id IS '租户ID（多租户隔离）';
COMMENT ON COLUMN inspection_time_slot.version IS '版本号（乐观锁，MyBatis-Flex @Version）';
COMMENT ON COLUMN inspection_time_slot.deleted IS '删除标记（0=未删除 1=已删除）';

-- 创建索引
CREATE INDEX idx_period_tenant_id ON inspection_time_period(tenant_id);
CREATE INDEX idx_period_category ON inspection_time_period(period_category);
CREATE INDEX idx_period_deleted ON inspection_time_period(deleted);
CREATE UNIQUE INDEX uk_period_name_tenant ON inspection_time_period(period_name, tenant_id);

CREATE INDEX idx_slot_period_id ON inspection_time_slot(period_id);
CREATE INDEX idx_slot_tenant_id ON inspection_time_slot(tenant_id);
CREATE INDEX idx_slot_order_num ON inspection_time_slot(order_num);
CREATE INDEX idx_slot_deleted ON inspection_time_slot(deleted);
-- 创建唯一约束（支持可延迟）
ALTER TABLE inspection_time_slot
ADD CONSTRAINT uk_slot_order_num_period_tenant UNIQUE (period_id, order_num, tenant_id)
DEFERRABLE INITIALLY DEFERRED;

-- 添加外键约束（逻辑外键，不强制物理外键）
-- ALTER TABLE inspection_time_slot ADD CONSTRAINT fk_slot_period
--     FOREIGN KEY (period_id) REFERENCES inspection_time_period(period_id);

-- 添加触发器：更新时自动更新update_time字段
CREATE OR REPLACE FUNCTION update_inspection_time_period_update_time()
RETURNS TRIGGER AS $$
BEGIN
    NEW.update_time = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_update_inspection_time_period_update_time
    BEFORE UPDATE ON inspection_time_period
    FOR EACH ROW
    EXECUTE FUNCTION update_inspection_time_period_update_time();

CREATE OR REPLACE FUNCTION update_inspection_time_slot_update_time()
RETURNS TRIGGER AS $$
BEGIN
    NEW.update_time = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_update_inspection_time_slot_update_time
    BEFORE UPDATE ON inspection_time_slot
    FOR EACH ROW
    EXECUTE FUNCTION update_inspection_time_slot_update_time();