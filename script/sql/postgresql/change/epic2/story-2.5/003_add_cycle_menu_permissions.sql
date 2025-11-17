-- =============================================
-- Epic 2 - Story 2.5: 巡检周期管理
-- 添加巡检周期管理菜单和权限（放置在巡检管理下）
-- 作者: James (Developer Agent)
-- 日期: 2025-11-16
-- =============================================

-- 获取巡检管理菜单的父菜单ID
DO $$
DECLARE
    parent_menu_id BIGINT;
    new_menu_id BIGINT;
BEGIN
    -- 查找巡检管理菜单
    SELECT menu_id INTO parent_menu_id
    FROM sys_menu
    WHERE menu_name = '巡检管理' AND status = '0';

    -- 如果找不到，创建父菜单
    IF parent_menu_id IS NULL THEN
        -- 获取下一个menu_id
        SELECT COALESCE(MAX(menu_id), 0) + 1 INTO new_menu_id FROM sys_menu;

        INSERT INTO sys_menu (
            menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache,
            menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark
        ) VALUES (
            new_menu_id, '巡检管理', 0, 2, '/inspection', NULL, 1, 0, 'M', '0', '0', NULL, 'system', 1, CURRENT_TIMESTAMP, 1, CURRENT_TIMESTAMP, '巡检管理菜单'
        ) RETURNING menu_id INTO parent_menu_id;
    END IF;

    -- 插入周期管理菜单
    -- 使用IF NOT EXISTS检查
    IF NOT EXISTS (SELECT 1 FROM sys_menu WHERE perms = 'inspection:cycle:list') THEN
        -- 获取下一个menu_id
        SELECT COALESCE(MAX(menu_id), 0) + 1 INTO new_menu_id FROM sys_menu;

        INSERT INTO sys_menu (
            menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache,
            menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark
        ) VALUES (
            new_menu_id, '周期管理', parent_menu_id, 1, 'cycle', 'inspection/config/cycle/index', 1, 0, 'C', '0', '0',
            'inspection:cycle:list', 'time', 1, CURRENT_TIMESTAMP, 1, CURRENT_TIMESTAMP, '巡检周期管理'
        );
        parent_menu_id := new_menu_id;
    ELSE
        -- 如果已存在，则更新
        UPDATE sys_menu SET
            menu_name = '周期管理',
            parent_id = parent_menu_id,
            update_time = CURRENT_TIMESTAMP
        WHERE perms = 'inspection:cycle:list';

        -- 获取刚插入的菜单ID
        SELECT menu_id INTO parent_menu_id
        FROM sys_menu
        WHERE perms = 'inspection:cycle:list' AND menu_name = '周期管理';
    END IF;

    -- 插入子菜单：新增
    IF NOT EXISTS (SELECT 1 FROM sys_menu WHERE perms = 'inspection:cycle:add') THEN
        SELECT COALESCE(MAX(menu_id), 0) + 1 INTO new_menu_id FROM sys_menu;
        INSERT INTO sys_menu (
            menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache,
            menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark
        ) VALUES (
            new_menu_id, '周期新增', parent_menu_id, 1, NULL, NULL, 1, 0, 'F', '0', '0',
            'inspection:cycle:add', '#', 1, CURRENT_TIMESTAMP, 1, CURRENT_TIMESTAMP, ''
        );
    END IF;

    -- 插入子菜单：修改
    IF NOT EXISTS (SELECT 1 FROM sys_menu WHERE perms = 'inspection:cycle:edit') THEN
        SELECT COALESCE(MAX(menu_id), 0) + 1 INTO new_menu_id FROM sys_menu;
        INSERT INTO sys_menu (
            menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache,
            menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark
        ) VALUES (
            new_menu_id, '周期修改', parent_menu_id, 2, NULL, NULL, 1, 0, 'F', '0', '0',
            'inspection:cycle:edit', '#', 1, CURRENT_TIMESTAMP, 1, CURRENT_TIMESTAMP, ''
        );
    END IF;

    -- 插入子菜单：删除
    IF NOT EXISTS (SELECT 1 FROM sys_menu WHERE perms = 'inspection:cycle:remove') THEN
        SELECT COALESCE(MAX(menu_id), 0) + 1 INTO new_menu_id FROM sys_menu;
        INSERT INTO sys_menu (
            menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache,
            menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark
        ) VALUES (
            new_menu_id, '周期删除', parent_menu_id, 3, NULL, NULL, 1, 0, 'F', '0', '0',
            'inspection:cycle:remove', '#', 1, CURRENT_TIMESTAMP, 1, CURRENT_TIMESTAMP, ''
        );
    END IF;

    -- 插入子菜单：查询
    IF NOT EXISTS (SELECT 1 FROM sys_menu WHERE perms = 'inspection:cycle:query') THEN
        SELECT COALESCE(MAX(menu_id), 0) + 1 INTO new_menu_id FROM sys_menu;
        INSERT INTO sys_menu (
            menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache,
            menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark
        ) VALUES (
            new_menu_id, '周期查询', parent_menu_id, 4, NULL, NULL, 1, 0, 'F', '0', '0',
            'inspection:cycle:query', '#', 1, CURRENT_TIMESTAMP, 1, CURRENT_TIMESTAMP, ''
        );
    END IF;
END $$;

-- 角色权限分配示例（分配给超级管理员角色，role_id = 1）
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, menu_id
FROM sys_menu
WHERE perms IN (
    'inspection:cycle:list',
    'inspection:cycle:add',
    'inspection:cycle:edit',
    'inspection:cycle:remove',
    'inspection:cycle:query'
)
AND NOT EXISTS (
    SELECT 1 FROM sys_role_menu rm
    WHERE rm.role_id = 1 AND rm.menu_id = sys_menu.menu_id
);
