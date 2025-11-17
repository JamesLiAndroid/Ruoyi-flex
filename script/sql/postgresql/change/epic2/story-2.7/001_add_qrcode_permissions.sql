-- =============================================
-- Epic 2 - Story 2.7: 点位二维码生成与管理
-- 添加二维码相关菜单和权限
-- 作者: James (Developer Agent)
-- 日期: 2025-11-17
-- =============================================

-- 插入批量生成二维码按钮（作为巡检点管理菜单的子按钮）
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, menu_type, perms, visible, status, create_time, update_time)
VALUES (2101, '批量生成二维码', 2001, 4, 'F', 'inspection:point:qrcode:batch', 0, 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 插入导出二维码ZIP按钮
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, menu_type, perms, visible, status, create_time, update_time)
VALUES (2102, '导出二维码ZIP', 2101, 1, 'F', 'inspection:point:qrcode:export', 0, 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 插入导出PDF模板按钮
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, menu_type, perms, visible, status, create_time, update_time)
VALUES (2103, '导出PDF模板', 2101, 2, 'F', 'inspection:point:qrcode:template', 0, 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 添加注释
COMMENT ON TABLE sys_menu IS '菜单权限表';
COMMENT ON COLUMN sys_menu.menu_id IS '菜单ID';
COMMENT ON COLUMN sys_menu.menu_name IS '菜单名称';
COMMENT ON COLUMN sys_menu.perms IS '权限标识字符串';

-- 权限说明：
-- inspection:point:query - 查询点位（用于单个二维码生成）
-- inspection:point:export - 导出权限（用于批量生成二维码）
-- inspection:point:qrcode:batch - 批量生成二维码
-- inspection:point:qrcode:export - 导出二维码ZIP
-- inspection:point:qrcode:template - 导出PDF模板
