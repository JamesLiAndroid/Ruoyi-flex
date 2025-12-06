-- =============================================
-- Epic 4 - Story 4.4: 强制拍照与巡查项目填写
-- 为inspection_point表添加强制拍照字段
-- 作者: James (Developer Agent)
-- 日期: 2025-11-26
-- =============================================

-- 添加is_photo_required字段到inspection_point表
ALTER TABLE inspection_point
ADD COLUMN IF NOT EXISTS is_photo_required SMALLINT DEFAULT 0
CHECK (is_photo_required IN (0, 1));

-- 添加字段注释
COMMENT ON COLUMN inspection_point.is_photo_required IS '是否强制拍照（0=否 1=是）';

-- 创建索引(可选,如果需要按此字段筛选)
CREATE INDEX IF NOT EXISTS idx_inspection_point_photo_required
ON inspection_point(is_photo_required);

-- =============================================
-- 验证SQL
-- =============================================
-- 验证字段添加成功
-- SELECT column_name, data_type, column_default, is_nullable
-- FROM information_schema.columns
-- WHERE table_name = 'inspection_point'
-- AND column_name = 'is_photo_required';

-- =============================================
-- 注意事项
-- =============================================
/*
1. is_photo_required字段默认值为0(不强制拍照)
2. 该字段控制移动端巡检时是否必须拍照才能完成点位
3. 使用CHECK约束确保值只能为0或1
4. 已有数据不受影响,默认为不强制拍照
*/
