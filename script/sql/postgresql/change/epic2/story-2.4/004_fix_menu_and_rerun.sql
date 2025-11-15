-- =============================================
-- Epic 2 - Story 2.4: 修复并重新执行菜单SQL
-- 清理旧的错误菜单数据，重新插入正确的菜单
-- 作者: James (Developer Agent)
-- 日期: 2025-11-14
-- =============================================

-- 1. 删除旧的错误菜单数据（如果存在）
-- 按照依赖顺序删除：先删除子菜单和按钮，再删除父菜单
DELETE FROM sys_menu WHERE menu_id IN (
    2008, 2009, 2010, 2011, 2012, 2013, 2014, 2015, 2016, 2017, 2018, 2019, 2020
);

-- 2. 创建时段定义管理菜单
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
    2012,
    '时段定义管理',
    2000,  -- 父菜单ID：巡检管理
    2,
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

-- 3. 创建时段定义管理的按钮权限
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

-- 4. 创建时段信息管理菜单（隐藏菜单）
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
    2017,
    '时段信息管理',
    2012,  -- 时段定义管理菜单ID
    1,
    'slot',
    'inspection/config/time-period/slot/index',
    'C',
    '1',  -- 隐藏菜单
    '0',
    'inspection:time-slot:list',
    'el-icon-time',
    CURRENT_TIMESTAMP,
    '时段信息管理子菜单'
);

-- 5. 创建时段信息管理的按钮权限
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

-- 6. 为管理员角色授予时段定义管理权限
-- 假设管理员角色ID为1
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, menu_id FROM sys_menu WHERE menu_id IN (
    2012, 2013, 2014, 2015, 2016, 2017, 2018, 2019, 2020, 2021, 2022, 2023, 2024
)
ON CONFLICT (role_id, menu_id) DO NOTHING;

-- 7. 验证插入结果
SELECT m.menu_id, m.menu_name, m.parent_id, m.perms, m.menu_type, m.visible
FROM sys_menu m
WHERE m.menu_id BETWEEN 2012 AND 2024
ORDER BY m.menu_id;
