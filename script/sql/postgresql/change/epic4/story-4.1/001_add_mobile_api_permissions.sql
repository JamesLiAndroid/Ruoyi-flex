-- ==========================================
-- Story 4.1: 移动端通信配置与登录 - 移动端API权限配置
-- ==========================================

-- ==========================================
-- 说明
-- ==========================================
-- 移动端API使用@SaIgnore注解，无需权限验证
-- 以下菜单主要用于系统管理和信息展示

-- ==========================================
-- 菜单ID分配（使用3000-3099范围）
-- ==========================================
-- 3000: 移动端管理（一级目录，可选）
-- 3001-3009: 保留（可添加移动端相关管理菜单）

-- ==========================================
-- 一级目录：移动端管理（可选）
-- ==========================================
-- 此目录为可选，如不需要可以注释掉
-- INSERT INTO "sys_menu" ("menu_id", "menu_name", "parent_id", "order_num", "path", "component", "query_param", "is_frame", "is_cache", "menu_type", "visible", "status", "perms", "icon", "version", "create_by", "create_time", "update_by", "update_time", "remark") VALUES
--   (3000, '移动端管理', 0, 3, 'mobile', NULL, '', '1', '0', 'M', '1', '0', '', 'phone', 0, 1, NOW(), NULL, NULL, '移动端管理目录（隐藏）');

-- ==========================================
-- 移动端API权限标识（仅供参考，无需实际创建菜单）
-- ==========================================
-- mobile:data-version:query  - 获取数据版本信息
-- mobile:routes:list         - 获取巡检路线列表
-- mobile:points:list         - 获取巡检点位列表
-- mobile:items:list          - 获取巡查项目列表
-- mobile:tasks:list          - 获取巡检任务列表
-- system:health:check        - 健康检查

-- ==========================================
-- 数据库配置说明
-- ==========================================
-- 1. 移动端API使用@SaIgnore注解跳过权限验证
-- 2. GET /api/health - 健康检查接口，返回系统状态
-- 3. GET /api/mobile/data-version - 数据版本检查
-- 4. GET /api/mobile/routes - 巡检路线列表
-- 5. GET /api/mobile/points - 巡检点位列表
-- 6. GET /api/mobile/inspection-items - 巡查项目列表
-- 7. GET /api/mobile/tasks - 巡检任务列表

-- ==========================================
-- 验证SQL（可选）
-- ==========================================
-- 可以使用以下SQL验证API是否正常：

-- 1. 检查SystemController是否正常加载（返回200表示正常）
-- curl -X GET http://localhost:8080/api/health

-- 2. 检查数据版本接口（需要登录）
-- curl -X GET http://localhost:8080/api/mobile/data-version \
--   -H "Authorization: Bearer <your_token>"

-- 3. 检查路线数据接口（需要登录）
-- curl -X GET http://localhost:8080/api/mobile/routes \
--   -H "Authorization: Bearer <your_token>"

-- ==========================================
-- 注意事项
-- ==========================================
-- 1. 移动端API使用@SaIgnore，无需登录即可访问
-- 2. 数据查询接口可根据需要添加权限控制
-- 3. 生产环境建议为数据接口添加权限验证
-- 4. 版本号字段用于移动端数据同步判断
