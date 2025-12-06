-- ====================================================================================
-- Story 4.2: 巡检任务与路线列表功能
-- 插入示例数据（用于测试）
-- Author: James (Developer Agent)
-- Date: 2025-11-25
-- ====================================================================================

-- 说明：
-- 本脚本插入一些示例数据用于测试
-- 实际生产环境请根据实际情况调整

-- ====================================================================================
-- 1. 准备测试数据
-- ====================================================================================

-- 设置租户ID（使用默认租户）
SET @tenant_id = 1;
SET @admin_user_id = 1;

-- ====================================================================================
-- 2. 插入巡检路线示例数据
-- ====================================================================================

-- 检查是否已有路线数据
SELECT route_id, route_name FROM inspection_route LIMIT 5;

-- 插入巡检路线（如果不存在）
INSERT INTO inspection_route (route_name, route_code, dept_id, cycle_id, period_id, is_enabled, create_time, update_time, create_by, update_by, tenant_id, version)
SELECT * FROM (
    SELECT '一号车间日常巡检', 'R001', 100, 1, 1, 1, NOW(), NOW(), 'admin', 'admin', @tenant_id, 1
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM inspection_route WHERE route_code = 'R001');

INSERT INTO inspection_route (route_name, route_code, dept_id, cycle_id, period_id, is_enabled, create_time, update_time, create_by, update_by, tenant_id, version)
SELECT * FROM (
    SELECT '二号车间日常巡检', 'R002', 100, 1, 1, 1, NOW(), NOW(), 'admin', 'admin', @tenant_id, 1
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM inspection_route WHERE route_code = 'R002');

INSERT INTO inspection_route (route_name, route_code, dept_id, cycle_id, period_id, is_enabled, create_time, update_time, create_by, update_by, tenant_id, version)
SELECT * FROM (
    SELECT '三号车间日常巡检', 'R003', 101, 1, 1, 1, NOW(), NOW(), 'admin', 'admin', @tenant_id, 1
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM inspection_route WHERE route_code = 'R003');

-- ====================================================================================
-- 3. 插入巡检点位示例数据
-- ====================================================================================

-- 检查是否已有点位数据
SELECT point_id, point_name, card_id FROM inspection_point LIMIT 5;

-- 插入巡检点位（如果不存在）
INSERT INTO inspection_point (point_name, point_code, location, dept_id, card_id, device_type, longitude, latitude, create_time, update_time, create_by, update_by, tenant_id, version)
SELECT * FROM (
    SELECT '1号变压器', 'P001', '一号车间东侧', 100, '04A2B3C4D5', '变压器', 116.397128, 39.916527, NOW(), NOW(), 'admin', 'admin', @tenant_id, 1
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM inspection_point WHERE point_code = 'P001');

INSERT INTO inspection_point (point_name, point_code, location, dept_id, card_id, device_type, longitude, latitude, create_time, update_time, create_by, update_by, tenant_id, version)
SELECT * FROM (
    SELECT '2号变压器', 'P002', '一号车间西侧', 100, '04A2B3C4D6', '变压器', 116.397228, 39.916627, NOW(), NOW(), 'admin', 'admin', @tenant_id, 1
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM inspection_point WHERE point_code = 'P002');

INSERT INTO inspection_point (point_name, point_code, location, dept_id, card_id, device_type, longitude, latitude, create_time, update_time, create_by, update_by, tenant_id, version)
SELECT * FROM (
    SELECT '1号配电柜', 'P003', '一号车间中间', 100, '04A2B3C4D7', '配电柜', 116.397328, 39.916727, NOW(), NOW(), 'admin', 'admin', @tenant_id, 1
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM inspection_point WHERE point_code = 'P003');

INSERT INTO inspection_point (point_name, point_code, location, dept_id, card_id, device_type, longitude, latitude, create_time, update_time, create_by, update_by, tenant_id, version)
SELECT * FROM (
    SELECT '2号配电柜', 'P004', '一号车间北侧', 100, '04A2B3C4D8', '配电柜', 116.397428, 39.916827, NOW(), NOW(), 'admin', 'admin', @tenant_id, 1
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM inspection_point WHERE point_code = 'P004');

INSERT INTO inspection_point (point_name, point_code, location, dept_id, card_id, device_type, longitude, latitude, create_time, update_time, create_by, update_by, tenant_id, version)
SELECT * FROM (
    SELECT '3号配电柜', 'P005', '一号车间南侧', 100, '04A2B3C4D9', '配电柜', 116.397528, 39.916927, NOW(), NOW(), 'admin', 'admin', @tenant_id, 1
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM inspection_point WHERE point_code = 'P005');

-- ====================================================================================
-- 4. 插入路线点位关联数据
-- ====================================================================================

-- 为路线R001分配点位
INSERT INTO inspection_route_point (route_id, point_id, point_order, sync_time, version)
SELECT r.route_id, p.point_id, p.point_order, NOW(), 1
FROM (SELECT route_id FROM inspection_route WHERE route_code = 'R001') r
CROSS JOIN (
    SELECT p.point_id, (@row_num := @row_num + 1) AS point_order
    FROM inspection_point p
    CROSS JOIN (SELECT @row_num := 0) t
    WHERE p.point_code IN ('P001', 'P002', 'P003', 'P004', 'P005')
    ORDER BY p.point_code
) p
WHERE NOT EXISTS (
    SELECT 1 FROM inspection_route_point
    WHERE route_id = r.route_id AND point_id = p.point_id
);

-- 为路线R002分配点位
INSERT INTO inspection_route_point (route_id, point_id, point_order, sync_time, version)
SELECT r.route_id, p.point_id, p.point_order, NOW(), 1
FROM (SELECT route_id FROM inspection_route WHERE route_code = 'R002') r
CROSS JOIN (
    SELECT p.point_id, (@row_num := @row_num + 1) AS point_order
    FROM inspection_point p
    CROSS JOIN (SELECT @row_num := 0) t
    WHERE p.point_code IN ('P001', 'P002', 'P003')
    ORDER BY p.point_code
) p
WHERE NOT EXISTS (
    SELECT 1 FROM inspection_route_point
    WHERE route_id = r.route_id AND point_id = p.point_id
);

-- ====================================================================================
-- 5. 插入巡查项目示例数据
-- ====================================================================================

-- 检查是否已有项目数据
SELECT item_id, item_name FROM inspection_item LIMIT 5;

-- 插入巡查项目（为每个点位分配3个项目）
INSERT INTO inspection_item (point_id, item_name, item_type, order_num, default_value, options, min_value, max_value, unit, description, create_time, update_time, create_by, update_by, tenant_id, version)
SELECT p.point_id, item.item_name, item.item_type, item.order_num, item.default_value, item.options, item.min_value, item.max_value, item.unit, item.description, NOW(), NOW(), 'admin', 'admin', @tenant_id, 1
FROM inspection_point p
CROSS JOIN (
    SELECT '温度检查' AS item_name, 'numeric' AS item_type, 1 AS order_num, '25' AS default_value, NULL AS options, '0' AS min_value, '100' AS max_value, '℃' AS unit, '检查设备温度是否正常' AS description
    UNION ALL
    SELECT '外观检查', 'status', 2, '正常', '["正常", "异常"]', NULL, NULL, NULL, '', '检查设备外观是否完好'
    UNION ALL
    SELECT '噪音检查', 'text', 3, '无异常', NULL, NULL, NULL, NULL, '', '记录设备运行声音情况'
) AS item
WHERE NOT EXISTS (
    SELECT 1 FROM inspection_item
    WHERE point_id = p.point_id AND item_name = item.item_name
);

-- ====================================================================================
-- 6. 插入巡检任务示例数据
-- ====================================================================================

-- 获取当前日期
SET @task_date = CURDATE();

-- 插入今日任务
INSERT INTO inspection_task (route_id, task_date, task_status, planned_start_time, planned_end_time, sync_time, version, create_time, update_time, create_by, update_by, tenant_id)
SELECT r.route_id, @task_date, 'NOT_STARTED',
       CONCAT(@task_date, ' 08:00:00'),
       CONCAT(@task_date, ' 16:00:00'),
       NOW(), 1, NOW(), NOW(), 'admin', 'admin', @tenant_id
FROM inspection_route r
WHERE r.route_code IN ('R001', 'R002', 'R003')
AND NOT EXISTS (
    SELECT 1 FROM inspection_task
    WHERE route_id = r.route_id AND task_date = @task_date
);

-- ====================================================================================
-- 7. 插入巡检记录示例数据（部分完成的任务）
-- ====================================================================================

-- 为任务添加一些已完成的记录
INSERT INTO inspection_record (task_id, point_id, inspector_id, verification_method, nfc_uid, inspection_time, sync_status, sync_time, create_time, update_time, create_by, update_by, tenant_id, version)
SELECT t.task_id, rrp.point_id, 1, 'NFC', p.card_id, NOW(), 'SYNCED', NOW(), NOW(), NOW(), 'admin', 'admin', @tenant_id, 1
FROM inspection_task t
JOIN inspection_route_point rrp ON t.route_id = rrp.route_id
JOIN inspection_point p ON rrp.point_id = p.point_id
WHERE t.task_status = 'NOT_STARTED'
AND rrp.point_order IN (1, 2)  -- 只为前两个点位创建记录
AND NOT EXISTS (
    SELECT 1 FROM inspection_record
    WHERE task_id = t.task_id AND point_id = rrp.point_id
)
LIMIT 4;

-- ====================================================================================
-- 8. 插入巡查项目结果示例数据
-- ====================================================================================

-- 为已完成的记录添加项目结果
INSERT INTO inspection_item_result (record_id, item_id, item_name, item_type, actual_value, is_abnormal, sync_status, sync_time, create_time, update_time, create_by, update_by, tenant_id, version)
SELECT ir.record_id, ii.item_id, ii.item_name, ii.item_type,
       CASE ii.item_type
           WHEN 'numeric' THEN '65'
           WHEN 'status' THEN '正常'
           WHEN 'text' THEN '设备运行正常，无异常声音'
       END AS actual_value,
       0 AS is_abnormal,
       'SYNCED' AS sync_status,
       NOW(), NOW(), NOW(), 'admin', 'admin', @tenant_id, 1
FROM inspection_record ir
JOIN inspection_item ii ON ir.point_id = ii.point_id
WHERE ir.sync_status = 'SYNCED'
AND NOT EXISTS (
    SELECT 1 FROM inspection_item_result
    WHERE record_id = ir.record_id AND item_id = ii.item_id
);

-- ====================================================================================
-- 9. 更新任务状态（将部分任务设为进行中）
-- ====================================================================================

-- 更新第一个任务为进行中
UPDATE inspection_task
SET task_status = 'IN_PROGRESS',
    start_time = CONCAT(@task_date, ' 08:00:00'),
    update_time = NOW(),
    update_by = 'system',
    version = version + 1
WHERE route_id = (SELECT route_id FROM inspection_route WHERE route_code = 'R001')
AND task_date = @task_date
AND version = 1;

-- ====================================================================================
-- 10. 验证示例数据
-- ====================================================================================

-- 查询路线及关联点位
SELECT
    r.route_name,
    r.route_code,
    COUNT(rrp.point_id) AS point_count
FROM inspection_route r
LEFT JOIN inspection_route_point rrp ON r.route_id = rrp.route_id
GROUP BY r.route_id, r.route_name, r.route_code
ORDER BY r.route_code;

-- 查询任务列表
SELECT
    t.task_id,
    r.route_name,
    t.task_date,
    t.task_status,
    t.planned_start_time,
    t.planned_end_time
FROM inspection_task t
JOIN inspection_route r ON t.route_id = r.route_id
ORDER BY t.task_date DESC, t.task_id;

-- 查询巡检记录统计
SELECT
    t.task_id,
    r.route_name,
    COUNT(ir.record_id) AS completed_points,
    COUNT(ii.result_id) AS filled_items
FROM inspection_task t
LEFT JOIN inspection_record ir ON t.task_id = ir.task_id
LEFT JOIN inspection_item_result ii ON ir.record_id = ii.record_id
GROUP BY t.task_id, r.route_name
ORDER BY t.task_id;

-- ====================================================================================
-- 11. 清理脚本（如果需要重新插入）
-- ====================================================================================

/*
-- 删除项目结果
TRUNCATE TABLE inspection_item_result;

-- 删除巡检记录
TRUNCATE TABLE inspection_record;

-- 删除路线点位关联
TRUNCATE TABLE inspection_route_point;

-- 删除任务
TRUNCATE TABLE inspection_task;

-- 删除项目
TRUNCATE TABLE inspection_item;

-- 删除点位
TRUNCATE TABLE inspection_point;

-- 删除路线
TRUNCATE TABLE inspection_route;
*/

-- ====================================================================================
-- 注意事项
-- ====================================================================================
/*
1. 示例数据仅用于测试，生产环境请根据实际情况调整
2. 所有时间字段使用NOW()和CURDATE()，实际使用时需要精确指定
3. 用户ID使用admin（ID=1），实际使用时需要指定真实巡检员ID
4. 任务状态：NOT_STARTED-未开始, IN_PROGRESS-进行中, COMPLETED-已完成
5. 验证方式：NFC-读卡验证, QRCODE-二维码验证
6. 同步状态：PENDING-待同步, SYNCED-已同步, FAILED-同步失败
7. 项目类型：status-状态型, numeric-数值型, text-文本型
*/
