-- ==========================================
-- Story 2.1: 巡检点基本信息管理 - 菜单和权限
-- ==========================================

-- ==========================================
-- 一级目录：巡检管理
-- ==========================================
INSERT INTO "sys_menu" ("menu_id", "menu_name", "parent_id", "order_num", "path", "component", "query_param", "is_frame", "is_cache", "menu_type", "visible", "status", "perms", "icon", "version", "create_by", "create_time", "update_by", "update_time", "remark") VALUES
  (2000, '巡检管理', 0, 2, 'inspection', NULL, '', '1', '0', 'M', '0', '0', '', 'validCode', 0, 1, NOW(), NULL, NULL, '巡检管理目录');

-- ==========================================
-- 二级菜单：巡检点管理
-- ==========================================
INSERT INTO "sys_menu" ("menu_id", "menu_name", "parent_id", "order_num", "path", "component", "query_param", "is_frame", "is_cache", "menu_type", "visible", "status", "perms", "icon", "version", "create_by", "create_time", "update_by", "update_time", "remark") VALUES
  (2001, '巡检点管理', 2000, 1, 'point', 'inspection/point/index', '', '1', '0', 'C', '0', '0', 'inspection:point:list', 'location', 0, 1, NOW(), NULL, NULL, '巡检点管理菜单');

-- ==========================================
-- 按钮权限：巡检点管理
-- ==========================================
INSERT INTO "sys_menu" ("menu_id", "menu_name", "parent_id", "order_num", "path", "component", "query_param", "is_frame", "is_cache", "menu_type", "visible", "status", "perms", "icon", "version", "create_by", "create_time", "update_by", "update_time", "remark") VALUES
  (2002, '巡检点查询', 2001, 1, '', '', '', '1', '0', 'F', '0', '0', 'inspection:point:query', '#', 0, 1, NOW(), NULL, NULL, ''),
  (2003, '巡检点新增', 2001, 2, '', '', '', '1', '0', 'F', '0', '0', 'inspection:point:add', '#', 0, 1, NOW(), NULL, NULL, ''),
  (2004, '巡检点修改', 2001, 3, '', '', '', '1', '0', 'F', '0', '0', 'inspection:point:edit', '#', 0, 1, NOW(), NULL, NULL, ''),
  (2005, '巡检点删除', 2001, 4, '', '', '', '1', '0', 'F', '0', '0', 'inspection:point:remove', '#', 0, 1, NOW(), NULL, NULL, ''),
  (2006, '巡检点导出', 2001, 5, '', '', '', '1', '0', 'F', '0', '0', 'inspection:point:export', '#', 0, 1, NOW(), NULL, NULL, '');

-- ==========================================
-- 说明
-- ==========================================
-- menu_type: M=目录, C=菜单, F=按钮
-- visible: 0=显示, 1=隐藏
-- status: 0=正常, 1=停用
-- is_frame: 0=是外链, 1=否
-- is_cache: 0=缓存, 1=不缓存
--
-- 菜单ID分配说明：
-- 2000: 巡检管理（一级目录）
-- 2001: 巡检点管理（二级菜单）
-- 2002-2006: 巡检点管理按钮权限
--
-- 权限标识说明：
-- inspection:point:list   - 查询权限（用于菜单显示和列表接口）
-- inspection:point:query  - 查询权限（用于详情接口）
-- inspection:point:add    - 新增权限
-- inspection:point:edit   - 修改权限
-- inspection:point:remove - 删除权限
-- inspection:point:export - 导出权限
