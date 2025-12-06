-- ================================================
-- Story 4.3.1: 二维码扫描替代方案 - 数据库优化
-- 创建时间: 2025-11-25
-- 描述: 为二维码扫描功能添加数据库索引优化
-- ================================================

-- 1. inspection_point表索引优化

-- 1.1 卡ID索引（用于二维码扫码匹配）
CREATE INDEX IF NOT EXISTS idx_point_card_id
  ON inspection_point(card_id)
  WHERE card_id IS NOT NULL;

-- 1.2 点位ID索引（用于老版本格式兼容）
CREATE INDEX IF NOT EXISTS idx_point_point_id
  ON inspection_point(point_id);

-- 1.3 卡ID大写索引（提高查询性能）
CREATE INDEX IF NOT EXISTS idx_point_card_id_upper
  ON inspection_point(UPPER(card_id))
  WHERE card_id IS NOT NULL;

-- 2. inspection_route_point表索引优化

-- 2.1 路线点位复合索引（route_id + point_order + point_id）
CREATE INDEX IF NOT EXISTS idx_route_point_composite
  ON inspection_route_point(route_id, point_order, point_id);

-- 2.2 路线下点位序号索引
CREATE INDEX IF NOT EXISTS idx_route_point_order
  ON inspection_route_point(route_id, point_order);

-- 3. inspection_record表索引优化

-- 3.1 任务记录索引（task_id）
CREATE INDEX IF NOT EXISTS idx_record_task
  ON inspection_record(task_id);

-- 3.2 点位记录索引（point_id）
CREATE INDEX IF NOT EXISTS idx_record_point
  ON inspection_record(point_id);

-- 3.3 验证方式和时间复合索引（用于扫码历史查询）
CREATE INDEX IF NOT EXISTS idx_record_method_time
  ON inspection_record(verification_method, inspection_time DESC);

-- 3.4 同步状态索引（用于数据同步）
CREATE INDEX IF NOT EXISTS idx_record_sync_status
  ON inspection_record(sync_status);

-- 3.5 卡ID索引（用于查询特定卡的所有记录）
CREATE INDEX IF NOT EXISTS idx_record_nfc_uid
  ON inspection_record(nfc_uid)
  WHERE nfc_uid IS NOT NULL;

-- 3.6 二维码内容索引（用于查询特定二维码的记录）
CREATE INDEX IF NOT EXISTS idx_record_qr_content
  ON inspection_record(qr_code_content)
  WHERE qr_code_content IS NOT NULL;

-- 4. inspection_item_result表索引优化

-- 4.1 记录关联索引（record_id）
CREATE INDEX IF NOT EXISTS idx_result_record
  ON inspection_item_result(record_id);

-- 4.2 项目关联索引（item_id）
CREATE INDEX IF NOT EXISTS idx_result_item
  ON inspection_item_result(item_id);

-- 4.3 同步状态索引（用于数据同步）
CREATE INDEX IF NOT EXISTS idx_result_sync_status
  ON inspection_item_result(sync_status);

-- 5. 创建查询统计视图（用于性能分析）

-- 5.1 点位扫码统计视图
CREATE OR REPLACE VIEW v_point_scan_stats AS
SELECT
  p.point_id,
  p.point_name,
  p.point_code,
  COUNT(ir.record_id) as scan_count,
  COUNT(CASE WHEN ir.verification_method = 'NFC' THEN 1 END) as nfc_scan_count,
  COUNT(CASE WHEN ir.verification_method = 'QRCODE' THEN 1 END) as qrcode_scan_count,
  MAX(ir.inspection_time) as last_scan_time
FROM inspection_point p
LEFT JOIN inspection_record ir ON p.point_id = ir.point_id
GROUP BY p.point_id, p.point_name, p.point_code;

-- 5.2 每日扫码统计视图
CREATE OR REPLACE VIEW v_daily_scan_stats AS
SELECT
  DATE(ir.inspection_time) as scan_date,
  COUNT(ir.record_id) as total_scans,
  COUNT(CASE WHEN ir.verification_method = 'NFC' THEN 1 END) as nfc_scans,
  COUNT(CASE WHEN ir.verification_method = 'QRCODE' THEN 1 END) as qrcode_scans,
  COUNT(DISTINCT ir.point_id) as unique_points_scanned
FROM inspection_record ir
GROUP BY DATE(ir.inspection_time)
ORDER BY scan_date DESC;

-- 6. 添加注释

COMMENT ON INDEX idx_point_card_id IS '点位卡ID索引，用于二维码扫码时根据卡ID查找点位';
COMMENT ON INDEX idx_point_point_id IS '点位ID索引，用于老版本格式兼容性';
COMMENT ON INDEX idx_point_card_id_upper IS '点位卡ID大写索引，提高查询性能';
COMMENT ON INDEX idx_route_point_composite IS '路线点位复合索引，加速路线下点位查询';
COMMENT ON INDEX idx_record_method_time IS '验证方式和时间复合索引，用于扫码历史查询';
COMMENT ON INDEX idx_record_nfc_uid IS 'NFC卡ID索引，用于查询特定卡的记录';
COMMENT ON INDEX idx_record_qr_content IS '二维码内容索引，用于查询特定二维码的记录';

COMMENT ON VIEW v_point_scan_stats IS '点位扫码统计视图，显示每个点位的扫码次数和验证方式统计';
COMMENT ON VIEW v_daily_scan_stats IS '每日扫码统计视图，显示每日扫码总数和验证方式分布';

-- 7. 索引使用情况查询示例

-- 7.1 查询索引使用情况
-- SELECT
--   schemaname,
--   tablename,
--   indexname,
--   idx_scan,
--   idx_tup_read,
--   idx_tup_fetch
-- FROM pg_stat_user_indexes
-- WHERE tablename IN ('inspection_point', 'inspection_route_point', 'inspection_record', 'inspection_item_result')
-- ORDER BY idx_scan DESC;

-- 7.2 查询未使用的索引（可以删除以节省空间）
-- SELECT
--   schemaname,
--   tablename,
--   indexname
-- FROM pg_stat_user_indexes
-- WHERE idx_scan = 0
--   AND tablename IN ('inspection_point', 'inspection_route_point', 'inspection_record', 'inspection_item_result');

-- 8. 性能优化查询示例

-- 8.1 高效查询：根据卡ID查找点位
-- EXPLAIN ANALYZE
-- SELECT p.*, rrp.point_order
-- FROM inspection_point p
-- JOIN inspection_route_point rrp ON p.point_id = rrp.point_id
-- WHERE rrp.route_id = 1
--   AND UPPER(p.card_id) = '04A2B3C4D5E6F7';

-- 8.2 高效查询：根据二维码内容查找记录
-- EXPLAIN ANALYZE
-- SELECT *
-- FROM inspection_record
-- WHERE qr_code_content LIKE 'INSPECT|P%'
--   AND verification_method = 'QRCODE'
-- ORDER BY inspection_time DESC
-- LIMIT 10;

-- 8.3 高效查询：统计每日扫码数据
-- EXPLAIN ANALYZE
-- SELECT
--   DATE(inspection_time) as scan_date,
--   COUNT(*) as scan_count
-- FROM inspection_record
-- WHERE inspection_time >= CURRENT_DATE - INTERVAL '30 days'
-- GROUP BY DATE(inspection_time)
-- ORDER BY scan_date;

-- 9. 维护建议

-- 9.1 定期更新统计信息（建议每周执行一次）
-- ANALYZE inspection_point;
-- ANALYZE inspection_route_point;
-- ANALYZE inspection_record;
-- ANALYZE inspection_item_result;

-- 9.2 清理旧的扫码记录（可选，建议保留3个月）
-- DELETE FROM inspection_record
-- WHERE inspection_time < CURRENT_DATE - INTERVAL '90 days'
--   AND sync_status = 'SYNCED';

-- 9.3 监控索引大小（定期检查索引是否过大）
-- SELECT
--   schemaname,
--   tablename,
--   indexname,
--   pg_size_pretty(pg_relation_size(indexrelid)) as index_size
-- FROM pg_stat_user_indexes
-- WHERE tablename IN ('inspection_point', 'inspection_route_point', 'inspection_record', 'inspection_item_result')
-- ORDER BY pg_relation_size(indexrelid) DESC;

-- 10. 注意事项

-- 10.1 索引创建后需要时间进行填充，大批量数据时请在低峰期执行
-- 10.2 如果表数据量较小（<1000条），索引效果可能不明显
-- 10.3 定期检查索引使用情况，删除长期未使用的索引
-- 10.4 监控查询性能，根据实际使用情况调整索引策略

-- ================================================
-- 文件结束
-- ================================================
