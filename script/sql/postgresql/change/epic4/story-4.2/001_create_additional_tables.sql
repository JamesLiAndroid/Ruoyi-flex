-- ====================================================================================
-- Story 4.2: 巡检任务与路线列表功能
-- 创建额外的数据库表
-- Author: James (Developer Agent)
-- Date: 2025-11-25
-- ====================================================================================

-- 1. 创建路线点位关联表（逻辑外键）
-- 用于存储路线与点位的关联关系（多对多）
CREATE TABLE IF NOT EXISTS inspection_route_point (
    route_id BIGINT NOT NULL COMMENT '路线ID（逻辑外键，关联inspection_route表）',
    point_id BIGINT NOT NULL COMMENT '点位ID（逻辑外键，关联inspection_point表）',
    point_order INT NOT NULL COMMENT '点位顺序，从1开始',
    sync_time TIMESTAMP COMMENT '同步时间戳',
    version INT DEFAULT 1 COMMENT '版本号（乐观锁）',
    PRIMARY KEY (route_id, point_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='路线点位关联表';

-- 2. 创建巡检记录表
-- 存储每次巡检的记录信息
CREATE TABLE IF NOT EXISTS inspection_record (
    record_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    task_id BIGINT NOT NULL COMMENT '任务ID（逻辑外键，关联inspection_task表）',
    point_id BIGINT NOT NULL COMMENT '点位ID（逻辑外键，关联inspection_point表）',
    inspector_id BIGINT NOT NULL COMMENT '巡检员ID',
    verification_method VARCHAR(20) DEFAULT 'NFC' COMMENT '验证方式（NFC/QRCODE）',
    nfc_uid VARCHAR(50) COMMENT 'NFC卡UID',
    qrcode_content TEXT COMMENT '二维码内容',
    inspection_time TIMESTAMP NOT NULL COMMENT '巡检时间',
    image_urls TEXT COMMENT '图片URL列表（JSON格式）',
    video_urls TEXT COMMENT '视频URL列表（JSON格式）',
    remark VARCHAR(500) COMMENT '备注信息',
    longitude DECIMAL(10, 6) COMMENT 'GPS经度',
    latitude DECIMAL(10, 6) COMMENT 'GPS纬度',
    sync_status VARCHAR(20) DEFAULT 'PENDING' COMMENT '同步状态（PENDING/SYNCED/FAILED）',
    sync_time TIMESTAMP COMMENT '同步时间戳',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by VARCHAR(64) COMMENT '创建人',
    update_by VARCHAR(64) COMMENT '更新人',
    tenant_id BIGINT COMMENT '租户ID',
    version INT DEFAULT 1 COMMENT '版本号（乐观锁）'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='巡检记录表';

-- 3. 创建巡查项目结果表
-- 存储每个巡查项目的实际填写结果
CREATE TABLE IF NOT EXISTS inspection_item_result (
    result_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '结果ID',
    record_id BIGINT NOT NULL COMMENT '记录ID（逻辑外键，关联inspection_record表）',
    item_id BIGINT NOT NULL COMMENT '项目ID（逻辑外键，关联inspection_item表）',
    item_name VARCHAR(100) NOT NULL COMMENT '项目名称（冗余存储，避免关联查询）',
    item_type VARCHAR(20) NOT NULL COMMENT '项目类型（status/numeric/text）',
    actual_value VARCHAR(200) NOT NULL COMMENT '实际填写值',
    is_abnormal SMALLINT DEFAULT 0 COMMENT '是否异常（0否/1是）',
    abnormal_remark VARCHAR(500) COMMENT '异常说明',
    sync_status VARCHAR(20) DEFAULT 'PENDING' COMMENT '同步状态（PENDING/SYNCED/FAILED）',
    sync_time TIMESTAMP COMMENT '同步时间戳',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by VARCHAR(64) COMMENT '创建人',
    update_by VARCHAR(64) COMMENT '更新人',
    tenant_id BIGINT COMMENT '租户ID',
    version INT DEFAULT 1 COMMENT '版本号（乐观锁）'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='巡查项目结果表';

-- ====================================================================================
-- 创建索引以提高查询性能
-- ====================================================================================

-- 路线点位关联表索引
CREATE INDEX idx_route_point_route ON inspection_route_point(route_id);
CREATE INDEX idx_route_point_point ON inspection_route_point(point_id);
CREATE INDEX idx_route_point_order ON inspection_route_point(route_id, point_order);

-- 巡检记录表索引
CREATE INDEX idx_record_task ON inspection_record(task_id);
CREATE INDEX idx_record_point ON inspection_record(point_id);
CREATE INDEX idx_record_inspector ON inspection_record(inspector_id);
CREATE INDEX idx_record_sync ON inspection_record(sync_status);
CREATE INDEX idx_record_time ON inspection_record(inspection_time);

-- 巡查项目结果表索引
CREATE INDEX idx_result_record ON inspection_item_result(record_id);
CREATE INDEX idx_result_item ON inspection_item_result(item_id);
CREATE INDEX idx_result_sync ON inspection_item_result(sync_status);

-- ====================================================================================
-- 添加必要的表注释
-- ====================================================================================

ALTER TABLE inspection_route_point COMMENT = '路线点位关联表（逻辑外键）';
ALTER TABLE inspection_record COMMENT = '巡检记录表（记录每次巡检的详细信息）';
ALTER TABLE inspection_item_result COMMENT = '巡查项目结果表（记录每个项目的填写结果）';

-- ====================================================================================
-- 验证SQL（可选）
-- ====================================================================================

-- 验证表创建成功
-- SELECT table_name, table_comment
-- FROM information_schema.tables
-- WHERE table_schema = DATABASE()
-- AND table_name IN ('inspection_route_point', 'inspection_record', 'inspection_item_result');

-- 验证索引创建成功
-- SHOW INDEX FROM inspection_route_point;
-- SHOW INDEX FROM inspection_record;
-- SHOW INDEX FROM inspection_item_result;

-- ====================================================================================
-- 注意事项
-- ====================================================================================
/*
1. 本SQL创建了3个新表，均使用逻辑外键设计，不创建物理外键约束
2. 所有表都包含tenant_id字段用于多租户隔离
3. 所有表都包含version字段用于乐观锁控制并发
4. 所有表都包含审计字段（create_time, update_time, create_by, update_by）
5. inspection_route_point表采用复合主键（route_id, point_id）
6. inspection_record和inspection_item_result表使用AUTO_INCREMENT自增主键
7. 巡检记录表支持离线模式，使用sync_status字段标识同步状态
*/
