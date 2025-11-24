-- =============================================
-- Epic 3 - Story 3.4: 手动任务生成
-- 添加巡检任务管理菜单和权限按钮
-- 作者: James (Developer Agent)
-- 日期: 2025-11-21
-- =============================================

-- 1. 创建任务管理菜单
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
    2040,  -- 手动指定ID（避免与story-3.1的2034冲突）
    '巡检任务管理',
    2000,  -- 父菜单ID：巡检管理
    4,  -- 排序号（1=巡检点, 2=时段, 3=路线, 4=任务）
    'task',
    'inspection/task/index',
    'C',
    '0',
    '0',
    'inspection:task:list',
    'el-icon-tickets',
    CURRENT_TIMESTAMP,
    '巡检任务管理菜单'
);

-- 2. 创建任务管理的按钮权限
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
(2041, '任务查询', 2040, 1, 'inspection:task:query', 'F', '0', '0', CURRENT_TIMESTAMP),
(2042, '任务生成', 2040, 2, 'inspection:task:generate', 'F', '0', '0', CURRENT_TIMESTAMP),
(2043, '任务修改', 2040, 3, 'inspection:task:edit', 'F', '0', '0', CURRENT_TIMESTAMP),
(2044, '任务删除', 2040, 4, 'inspection:task:remove', 'F', '0', '0', CURRENT_TIMESTAMP),
(2045, '任务导出', 2040, 5, 'inspection:task:export', 'F', '0', '0', CURRENT_TIMESTAMP);

-- 3. 验证插入结果
-- SELECT m.menu_id, m.menu_name, m.parent_id, m.perms, m.menu_type
-- FROM sys_menu m
-- WHERE m.menu_name LIKE '%任务%'
-- ORDER BY m.parent_id, m.order_num;
