-- =============================================
-- Story 1.2: 基于角色的权限控制
-- 添加预定义角色：部门管理员、巡检员
-- Database: PostgreSQL 14+
-- =============================================

-- 部门管理员：负责本部门设备管理和人员管理
-- 数据权限：本部门及以下（data_scope='4'）
INSERT INTO sys_role (
    role_id,
    tenant_id,
    role_name,
    role_key,
    role_sort,
    data_scope,
    menu_check_strictly,
    dept_check_strictly,
    status,
    version,
    del_flag,
    create_by,
    create_time,
    update_by,
    update_time,
    remark
) VALUES (
    2,
    1,
    '部门管理员',
    'dept_manager',
    2,
    '4',
    '1',
    '1',
    '0',
    0,
    0,
    1,
    CURRENT_TIMESTAMP,
    NULL,
    NULL,
    '负责本部门设备管理和人员管理'
);

-- 巡检员：执行设备巡检任务
-- 数据权限：仅本人（data_scope='5'）
INSERT INTO sys_role (
    role_id,
    tenant_id,
    role_name,
    role_key,
    role_sort,
    data_scope,
    menu_check_strictly,
    dept_check_strictly,
    status,
    version,
    del_flag,
    create_by,
    create_time,
    update_by,
    update_time,
    remark
) VALUES (
    3,
    1,
    '巡检员',
    'inspector',
    3,
    '5',
    '1',
    '1',
    '0',
    0,
    0,
    1,
    CURRENT_TIMESTAMP,
    NULL,
    NULL,
    '执行设备巡检任务'
);

-- 说明：
-- 1. 菜单权限（sys_role_menu）不在此预设，由超级管理员在后台管理界面分配
-- 2. data_scope说明：
--    '1' = 全部数据权限（SuperAdminRole）
--    '2' = 自定义数据权限
--    '3' = 本部门数据权限
--    '4' = 本部门及以下数据权限（部门管理员）
--    '5' = 仅本人数据权限（巡检员）
