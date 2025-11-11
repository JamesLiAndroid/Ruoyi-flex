-- ==========================================
-- Story 2.2: 巡检点批量导入导出 - 权限
-- ==========================================

-- ==========================================
-- 按钮权限：巡检点导入
-- ==========================================
-- 说明：Story 2.1已创建导出权限(2006)，此处只需添加导入权限
INSERT INTO "sys_menu" ("menu_id", "menu_name", "parent_id", "order_num", "path", "component", "query_param", "is_frame", "is_cache", "menu_type", "visible", "status", "perms", "icon", "version", "create_by", "create_time", "update_by", "update_time", "remark") VALUES
  (2007, '巡检点导入', 2001, 6, '', '', '', '1', '0', 'F', '0', '0', 'inspection:point:import', '#', 0, 1, NOW(), NULL, NULL, '巡检点导入权限');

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
-- 2001: 巡检点管理（二级菜单，Story 2.1创建）
-- 2007: 巡检点导入（按钮权限，Story 2.2新增）
--
-- 权限标识说明：
-- inspection:point:import - 导入权限（包含模板下载、导入数据、导出失败记录）
--
-- API接口与权限对应关系：
-- GET  /inspection/point/import/template  - 下载导入模板（需要 inspection:point:import 权限）
-- POST /inspection/point/import           - 导入数据（需要 inspection:point:import 权限）
-- POST /inspection/point/import/failure   - 导出失败记录（需要 inspection:point:import 权限）
-- POST /inspection/point/export           - 导出数据（需要 inspection:point:export 权限，Story 2.1已创建）
