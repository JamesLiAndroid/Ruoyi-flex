-- =============================================
-- Epic 3 - Story 3.2: 路线点位搜索功能
-- 为 inspection_point 表添加设备类型字段
-- 作者: James (Developer Agent)
-- 日期: 2025-11-20
-- =============================================

-- 添加设备类型字段
ALTER TABLE inspection_point
ADD COLUMN device_type VARCHAR(50);

-- 创建索引以提升搜索性能
CREATE INDEX idx_inspection_point_device_type ON inspection_point(device_type);

-- 添加字段注释
COMMENT ON COLUMN inspection_point.device_type IS '设备类型（数据字典 device_type，如：变压器、配电柜、水泵）';

-- 说明：此字段允许为 NULL，现有数据无需回填
