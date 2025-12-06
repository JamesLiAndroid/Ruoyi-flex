-- ====================================================================================
-- Story 4.2: 巡检任务与路线列表功能
-- 添加移动端API的菜单权限配置
-- Author: James (Developer Agent)
-- Date: 2025-11-25
-- ====================================================================================

-- 说明：
-- 移动端API使用@SaIgnore注解，无需权限验证
-- 此文件主要为Web管理端预留（如任务分配、任务统计等功能）

-- ====================================================================================
-- 1. 检查移动端相关菜单是否存在
-- ====================================================================================

-- 检查菜单是否存在
SELECT menu_id, menu_name, menu_type, path
FROM sys_menu
WHERE menu_name LIKE '%移动端%' OR menu_name LIKE '%任务%';

-- ====================================================================================
-- 2. 插入移动端任务管理菜单（如果不存在）
-- ====================================================================================

-- 插入父菜单：移动端管理
INSERT INTO sys_menu (menu_name, menu_type, path, component, permission, visible, status, order_num, icon, is_frame, is_cache)
SELECT '移动端管理', 'M', '/mobile', NULL, '', '1', '0', 8, 'mobile', 0, 0
WHERE NOT EXISTS (
    SELECT 1 FROM sys_menu WHERE menu_name = '移动端管理' AND menu_type = 'M'
);

-- 获取移动端管理菜单ID
SET @mobile_menu_id = (SELECT menu_id FROM sys_menu WHERE menu_name = '移动端管理');

-- 插入子菜单：任务管理
INSERT INTO sys_menu (parent_id, menu_name, menu_type, path, component, permission, visible, status, order_num, icon, is_frame, is_cache)
SELECT @mobile_menu_id, '任务管理', 'C', '/mobile/task', 'mobile/task/index', '', '1', '0', 1, 'task', 0, 0
WHERE NOT EXISTS (
    SELECT 1 FROM sys_menu WHERE menu_name = '任务管理' AND parent_id = @mobile_menu_id
);

-- 插入子菜单：巡检记录
INSERT INTO sys_menu (parent_id, menu_name, menu_type, path, component, permission, visible, status, order_num, icon, is_frame, is_cache)
SELECT @mobile_menu_id, '巡检记录', 'C', '/mobile/record', 'mobile/record/index', '', '1', '0', 2, 'record', 0, 0
WHERE NOT EXISTS (
    SELECT 1 FROM sys_menu WHERE menu_name = '巡检记录' AND parent_id = @mobile_menu_id
);

-- 插入子菜单：数据统计
INSERT INTO sys_menu (parent_id, menu_name, menu_type, path, component, permission, visible, status, order_num, icon, is_frame, is_cache)
SELECT @mobile_menu_id, '数据统计', 'C', '/mobile/statistics', 'mobile/statistics/index', '', '1', '0', 3, 'statistics', 0, 0
WHERE NOT EXISTS (
    SELECT 1 FROM sys_menu WHERE menu_name = '数据统计' AND parent_id = @mobile_menu_id
);

-- ====================================================================================
-- 3. 添加API接口权限（预留）
-- ====================================================================================

-- 注意：移动端API使用@SaIgnore，无需权限验证
-- 以下权限配置主要为Web管理端预留

-- 任务查询权限
INSERT INTO sys_menu (parent_id, menu_name, menu_type, path, component, permission, visible, status, order_num, is_frame, is_cache)
SELECT @mobile_menu_id, '任务查询', 'F', NULL, NULL, 'mobile:task:query', '1', '0', 1, 0, 0
WHERE NOT EXISTS (
    SELECT 1 FROM sys_menu WHERE permission = 'mobile:task:query'
);

-- 任务新增权限
INSERT INTO sys_menu (parent_id, menu_name, menu_type, path, component, permission, visible, status, order_num, is_frame, is_cache)
SELECT @mobile_menu_id, '任务新增', 'F', NULL, NULL, 'mobile:task:add', '1', '0', 2, 0, 0
WHERE NOT EXISTS (
    SELECT 1 FROM sys_menu WHERE permission = 'mobile:task:add'
);

-- 任务修改权限
INSERT INTO sys_menu (parent_id, menu_name, menu_type, path, component, permission, visible, status, order_num, is_frame, is_cache)
SELECT @mobile_menu_id, '任务修改', 'F', NULL, NULL, 'mobile:task:edit', '1', '0', 3, 0, 0
WHERE NOT EXISTS (
    SELECT 1 FROM sys_menu WHERE permission = 'mobile:task:edit'
);

-- 任务删除权限
INSERT INTO sys_menu (parent_id, menu_name, menu_type, path, component, permission, visible, status, order_num, is_frame, is_cache)
SELECT @mobile_menu_id, '任务删除', 'F', NULL, NULL, 'mobile:task:remove', '1', '0', 4, 0, 0
WHERE NOT EXISTS (
    SELECT 1 FROM sys_menu WHERE permission = 'mobile:task:remove'
);

-- 任务导出权限
INSERT INTO sys_menu (parent_id, menu_name, menu_type, path, component, permission, visible, status, order_num, is_frame, is_cache)
SELECT @mobile_menu_id, '任务导出', 'F', NULL, NULL, 'mobile:task:export', '1', '0', 5, 0, 0
WHERE NOT EXISTS (
    SELECT 1 FROM sys_menu WHERE permission = 'mobile:task:export'
);

-- ====================================================================================
-- 4. 创建移动端巡检员角色（预留）
-- ====================================================================================

-- 检查角色是否存在
SELECT role_id, role_name, role_key
FROM sys_role
WHERE role_key = 'mobile_inspector';

-- 插入移动端巡检员角色
INSERT INTO sys_role (role_name, role_key, role_sort, status, del_flag, create_time)
SELECT '移动端巡检员', 'mobile_inspector', 6, '0', '0', NOW()
WHERE NOT EXISTS (
    SELECT 1 FROM sys_role WHERE role_key = 'mobile_inspector'
);

-- 获取角色ID
SET @mobile_role_id = (SELECT role_id FROM sys_role WHERE role_key = 'mobile_inspector');

-- ====================================================================================
-- 5. 分配权限给移动端巡检员角色
-- ====================================================================================

-- 分配菜单权限
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT DISTINCT @mobile_role_id, menu_id
FROM sys_menu
WHERE permission IN (
    'mobile:task:query',
    'mobile:task:add',
    'mobile:task:edit',
    'mobile:task:remove',
    'mobile:task:export'
)
AND NOT EXISTS (
    SELECT 1 FROM sys_role_menu
    WHERE role_id = @mobile_role_id AND menu_id = sys_menu.menu_id
);

-- ====================================================================================
-- 6. 验证权限配置
-- ====================================================================================

-- 查询所有移动端相关菜单
SELECT
    m.menu_id,
    m.parent_id,
    m.menu_name,
    m.menu_type,
    m.path,
    m.permission,
    m.status,
    (SELECT menu_name FROM sys_menu WHERE menu_id = m.parent_id) AS parent_name
FROM sys_menu m
WHERE m.menu_name LIKE '%移动端%'
   OR m.permission LIKE 'mobile:%'
ORDER BY m.order_num;

-- 查询移动端巡检员角色权限
SELECT
    r.role_id,
    r.role_name,
    r.role_key,
    m.menu_name,
    m.permission
FROM sys_role r
LEFT JOIN sys_role_menu rm ON r.role_id = rm.role_id
LEFT JOIN sys_menu m ON rm.menu_id = m.menu_id
WHERE r.role_key = 'mobile_inspector'
ORDER BY m.order_num;

-- ====================================================================================
-- 7. 清理脚本（如果需要重新执行）
-- ====================================================================================

/*
-- 删除角色菜单关联
DELETE FROM sys_role_menu WHERE role_id = @mobile_role_id;

-- 删除权限菜单
DELETE FROM sys_menu WHERE permission LIKE 'mobile:%';

-- 删除角色
DELETE FROM sys_role WHERE role_key = 'mobile_inspector';

-- 删除父菜单
DELETE FROM sys_menu WHERE menu_name = '移动端管理';

-- 重置自增ID（如果需要）
ALTER TABLE sys_role AUTO_INCREMENT = 1;
ALTER TABLE sys_menu AUTO_INCREMENT = 1;
*/

-- ====================================================================================
-- 注意事项
-- ====================================================================================
/*
1. 移动端API使用@SaIgnore注解，无需权限验证
2. 此权限配置主要为Web管理端预留（如任务分配、任务统计等）
3. 移动端巡检员通过Token认证，无需分配菜单权限
4. 如需限制特定用户访问Web管理端，可通过分配角色实现
5. 权限编码格式：模块:资源:操作（mobile:task:query）
6. menu_type: M-目录, C-菜单, F-按钮
*/
