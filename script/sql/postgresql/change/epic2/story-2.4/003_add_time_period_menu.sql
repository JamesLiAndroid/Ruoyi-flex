-- =============================================
-- Epic 2 - Story 2.4: 时段定义管理
-- 添加菜单和权限按钮
-- 作者: James (Developer Agent)
-- 日期: 2025-11-13
-- =============================================

-- 1. 获取父菜单ID（巡检配置菜单）
-- 假设父菜单的菜单键为 'inspection:config'
-- 如果父菜单不存在，需要先创建父菜单

-- 检查父菜单是否存在
-- SELECT menu_id FROM sys_menu WHERE menu_key = 'inspection:config';

-- 如果父菜单不存在，创建父菜单（可选）
-- INSERT INTO sys_menu (
--     menu_name, parent_id, order_num, path, component,
--     menu_type, visible, status, perms, icon, create_time
-- ) VALUES (
--     '巡检配置', 0, 5, 'inspection', NULL,
--     'M', '0', '0', 'inspection:config', 'el-icon-s-operation', CURRENT_TIMESTAMP
-- );

-- 2. 创建时段定义管理菜单
-- 使用手动指定的ID，避免序列依赖问题
-- 挂在"巡检管理"(menu_id=2000)目录下
INSERT INTO sys_menu (
    menu_id,
    menu_name,
    parent_id,
    order_num,
    path,
    component,
    menu_type,
    visible,
    status,
    perms,
    icon,
    create_time,
    remark
) VALUES (
    2012,  -- 手动指定ID（避免与story-2.3的2007-2011冲突）
    '时段定义管理',
    2000,  -- 父菜单ID：巡检管理
    2,  -- 排序号
    'time-period',
    'inspection/config/time-period/index',
    'C',
    '0',
    '0',
    'inspection:time-period:list',
    'el-icon-time',
    CURRENT_TIMESTAMP,
    '巡检时段定义管理菜单'
);

-- 获取刚插入的菜单ID
-- SELECT currval('sys_menu_menu_id_seq');

-- 3. 创建时段定义管理的按钮权限
-- 使用手动指定的ID，避免序列依赖问题
INSERT INTO sys_menu (
    menu_id,
    menu_name,
    parent_id,
    order_num,
    perms,
    menu_type,
    visible,
    status,
    create_time
) VALUES
(2013, '时段定义查询', 2012, 1, 'inspection:time-period:query', 'F', '0', '0', CURRENT_TIMESTAMP),
(2014, '时段定义新增', 2012, 2, 'inspection:time-period:add', 'F', '0', '0', CURRENT_TIMESTAMP),
(2015, '时段定义修改', 2012, 3, 'inspection:time-period:edit', 'F', '0', '0', CURRENT_TIMESTAMP),
(2016, '时段定义删除', 2012, 4, 'inspection:time-period:remove', 'F', '0', '0', CURRENT_TIMESTAMP);

-- 4. 创建时段信息管理的按钮权限
-- 先创建时段信息管理菜单（作为子菜单）
-- 使用手动指定的ID，避免序列依赖问题
INSERT INTO sys_menu (
    menu_id,
    menu_name,
    parent_id,
    order_num,
    path,
    component,
    menu_type,
    visible,
    status,
    perms,
    icon,
    create_time,
    remark
) VALUES (
    2017,  -- 手动指定ID
    '时段信息管理',
    2012,  -- 时段定义管理菜单ID
    1,
    'slot',
    'inspection/config/time-period/slot/index',
    'C',
    '1',  -- 隐藏菜单（通过详情页面进入）
    '0',
    'inspection:time-slot:list',
    'el-icon-time',
    CURRENT_TIMESTAMP,
    '时段信息管理子菜单'
);

-- 创建时段信息管理的按钮权限
-- 使用手动指定的ID，避免序列依赖问题
INSERT INTO sys_menu (
    menu_id,
    menu_name,
    parent_id,
    order_num,
    perms,
    menu_type,
    visible,
    status,
    create_time
) VALUES
(2018, '时段信息查询', 2017, 1, 'inspection:time-slot:query', 'F', '0', '0', CURRENT_TIMESTAMP),
(2019, '时段信息新增', 2017, 2, 'inspection:time-slot:add', 'F', '0', '0', CURRENT_TIMESTAMP),
(2020, '时段信息修改', 2017, 3, 'inspection:time-slot:edit', 'F', '0', '0', CURRENT_TIMESTAMP),
(2021, '时段信息删除', 2017, 4, 'inspection:time-slot:remove', 'F', '0', '0', CURRENT_TIMESTAMP),
(2022, '时段信息上移', 2017, 5, 'inspection:time-slot:edit', 'F', '0', '0', CURRENT_TIMESTAMP),
(2023, '时段信息下移', 2017, 6, 'inspection:time-slot:edit', 'F', '0', '0', CURRENT_TIMESTAMP),
(2024, '时段信息批量生成', 2017, 7, 'inspection:time-slot:add', 'F', '0', '0', CURRENT_TIMESTAMP);

-- 5. 验证插入结果
-- SELECT m.menu_id, m.menu_name, m.parent_id, m.perms, m.menu_type
-- FROM sys_menu m
-- WHERE m.menu_name LIKE '%时段%'
-- ORDER BY m.parent_id, m.order_num;