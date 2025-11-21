-- =============================================
-- Epic 3 - Story 3.1: 巡检路线基本信息管理
-- 添加菜单和权限按钮
-- 作者: James (Developer Agent)
-- 日期: 2025-11-18
-- =============================================

-- 1. 创建路线管理菜单
-- 挂在"巡检管理"(menu_id=2000)目录下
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
    2025,  -- 手动指定ID（避免与story-2.4的2012-2024冲突）
    '巡检路线管理',
    2000,  -- 父菜单ID：巡检管理
    3,  -- 排序号（1=巡检点, 2=时段, 3=路线）
    'route',
    'inspection/config/route/index',
    'C',
    '0',
    '0',
    'inspection:route:list',
    'el-icon-guide',
    CURRENT_TIMESTAMP,
    '巡检路线管理菜单'
);

-- 2. 创建路线管理的按钮权限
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
(2026, '路线查询', 2025, 1, 'inspection:route:query', 'F', '0', '0', CURRENT_TIMESTAMP),
(2027, '路线新增', 2025, 2, 'inspection:route:add', 'F', '0', '0', CURRENT_TIMESTAMP),
(2028, '路线修改', 2025, 3, 'inspection:route:edit', 'F', '0', '0', CURRENT_TIMESTAMP),
(2029, '路线删除', 2025, 4, 'inspection:route:remove', 'F', '0', '0', CURRENT_TIMESTAMP),
(2030, '路线点位绑定', 2025, 5, 'inspection:route:edit', 'F', '0', '0', CURRENT_TIMESTAMP),
(2031, '路线点位解绑', 2025, 6, 'inspection:route:edit', 'F', '0', '0', CURRENT_TIMESTAMP),
(2032, '路线点位上移', 2025, 7, 'inspection:route:edit', 'F', '0', '0', CURRENT_TIMESTAMP),
(2033, '路线点位下移', 2025, 8, 'inspection:route:edit', 'F', '0', '0', CURRENT_TIMESTAMP);

-- 3. 创建路线点位管理的按钮权限
-- 先创建路线点位管理菜单（作为子菜单）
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
    2034,  -- 手动指定ID
    '路线点位管理',
    2025,  -- 巡检路线管理菜单ID
    1,
    'points',
    'inspection/config/route/points/index',
    'C',
    '1',  -- 隐藏菜单（通过路线详情页面进入）
    '0',
    'inspection:route:point:list',
    'el-icon-location',
    CURRENT_TIMESTAMP,
    '路线点位管理子菜单'
);

-- 4. 创建路线点位管理的按钮权限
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
(2035, '路线点位查询', 2034, 1, 'inspection:route:point:query', 'F', '0', '0', CURRENT_TIMESTAMP),
(2036, '路线点位新增', 2034, 2, 'inspection:route:point:add', 'F', '0', '0', CURRENT_TIMESTAMP),
(2037, '路线点位修改', 2034, 3, 'inspection:route:point:edit', 'F', '0', '0', CURRENT_TIMESTAMP),
(2038, '路线点位删除', 2034, 4, 'inspection:route:point:remove', 'F', '0', '0', CURRENT_TIMESTAMP);

-- 5. 验证插入结果
-- SELECT m.menu_id, m.menu_name, m.parent_id, m.perms, m.menu_type
-- FROM sys_menu m
-- WHERE m.menu_name LIKE '%路线%'
-- ORDER BY m.parent_id, m.order_num;
