-- =============================================
-- Epic 4 - Story 4.4: 强制拍照与巡查项目填写
-- 为inspection_record表添加照片相关字段
-- 作者: James (Developer Agent)
-- 日期: 2025-11-26
-- =============================================

-- 检查表是否存在,如果不存在则说明还未执行Story 4.2的SQL
-- DO $$
-- BEGIN
--   IF NOT EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'inspection_record') THEN
--     RAISE EXCEPTION '表inspection_record不存在,请先执行Story 4.2的SQL';
--   END IF;
-- END $$;

-- 添加photo_count字段
ALTER TABLE inspection_record
ADD COLUMN IF NOT EXISTS photo_count INTEGER DEFAULT 0;

-- 添加photo_paths字段(存储照片路径,逗号分隔)
ALTER TABLE inspection_record
ADD COLUMN IF NOT EXISTS photo_paths TEXT;

-- 添加字段注释
COMMENT ON COLUMN inspection_record.photo_count IS '照片数量';
COMMENT ON COLUMN inspection_record.photo_paths IS '照片路径列表(逗号分隔,如:path1.jpg,path2.jpg)';

-- 创建索引(可选,用于统计分析)
CREATE INDEX IF NOT EXISTS idx_inspection_record_photo_count
ON inspection_record(photo_count);

-- =============================================
-- 数据迁移(如果需要)
-- =============================================
-- 如果之前使用image_urls字段存储照片,可以迁移数据
-- 这里暂不执行,保留image_urls字段兼容性
-- UPDATE inspection_record
-- SET photo_paths = image_urls,
--     photo_count = (LENGTH(image_urls) - LENGTH(REPLACE(image_urls, ',', '')) + 1)
-- WHERE image_urls IS NOT NULL AND image_urls != '';

-- =============================================
-- 验证SQL
-- =============================================
-- 验证字段添加成功
-- SELECT column_name, data_type, column_default, is_nullable
-- FROM information_schema.columns
-- WHERE table_name = 'inspection_record'
-- AND column_name IN ('photo_count', 'photo_paths');

-- =============================================
-- 注意事项
-- =============================================
/*
1. photo_count字段用于快速统计照片数量,默认值为0
2. photo_paths字段存储照片文件路径,多个路径用逗号分隔
3. 保留原有的image_urls字段,保持向后兼容
4. 移动端上传照片后,应同时更新photo_count和photo_paths字段
5. 照片存储格式示例: "record_001_1638345600000.jpg,record_001_1638345601000.jpg"
*/
