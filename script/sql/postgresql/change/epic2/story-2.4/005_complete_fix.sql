-- =============================================
-- Epic 2 - Story 2.4: 完整修复脚本
-- 包含字典、菜单的完整初始化
-- 作者: James (Developer Agent)
-- 日期: 2025-11-14
-- =============================================

-- ========================================
-- 第一部分：清理旧数据（如果存在）
-- ========================================

-- 1. 删除旧的菜单数据
DELETE FROM sys_role_menu WHERE menu_id BETWEEN 2008 AND 2024;
DELETE FROM sys_menu WHERE menu_id BETWEEN 2008 AND 2024;

-- 2. 删除旧的字典数据
DELETE FROM sys_dict_data WHERE dict_type = 'time_period_category';
DELETE FROM sys_dict_type WHERE dict_type = 'time_period_category';

-- ========================================
-- 第二部分：插入时段类别字典
-- ========================================

-- 插入字典类型
INSERT INTO sys_dict_type (
    dict_id,
    dict_name,
    dict_type,
    tenant_id,
    version,
    create_by,
    create_time,
    update_by,
    update_time,
    remark
) VALUES (
    1000,
    '时段类别',
    'time_period_category',
    1,
    0,
    1,
    CURRENT_TIMESTAMP,
    1,
    CURRENT_TIMESTAMP,
    '巡检时段类别字典'
)
ON CONFLICT (dict_id) DO UPDATE SET
    dict_name = EXCLUDED.dict_name,
    dict_type = EXCLUDED.dict_type,
    update_time = CURRENT_TIMESTAMP;

-- 插入字典数据
INSERT INTO sys_dict_data (
    dict_code,
    dict_sort,
    dict_label,
    dict_value,
    dict_type,
    tenant_id,
    version,
    create_by,
    create_time,
    update_by,
    update_time,
    remark
) VALUES
(1001, 1, '三班倒', 'THREE_SHIFT', 'time_period_category', 1, 0, 1, CURRENT_TIMESTAMP, 1, CURRENT_TIMESTAMP, '建议配置3个时段（早班、中班、晚班）'),
(1002, 2, '两班倒', 'TWO_SHIFT', 'time_period_category', 1, 0, 1, CURRENT_TIMESTAMP, 1, CURRENT_TIMESTAMP, '建议配置2个时段（白班、夜班）'),
(1003, 3, '24小时', 'FULL_DAY', 'time_period_category', 1, 0, 1, CURRENT_TIMESTAMP, 1, CURRENT_TIMESTAMP, '建议配置12或24个时段'),
(1004, 4, '单班', 'SINGLE_SHIFT', 'time_period_category', 1, 0, 1, CURRENT_TIMESTAMP, 1, CURRENT_TIMESTAMP, '建议配置1个时段')
ON CONFLICT (dict_code) DO UPDATE SET
    dict_label = EXCLUDED.dict_label,
    dict_value = EXCLUDED.dict_value,
    update_time = CURRENT_TIMESTAMP;

-- ========================================
-- 第三部分：插入时段定义管理菜单
-- ========================================

-- 1. 时段定义管理主菜单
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
    2000,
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

-- 2. 时段定义管理按钮权限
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

-- 3. 时段信息管理菜单（隐藏）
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
    2012,
    1,
    'slot',
    'inspection/config/time-period/slot/index',
    'C',
    '1',
    '0',
    'inspection:time-slot:list',
    'el-icon-time',
    CURRENT_TIMESTAMP,
    '时段信息管理子菜单'
);

-- 4. 时段信息管理按钮权限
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

-- ========================================
-- 第四部分：为管理员角色授予权限
-- ========================================
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, menu_id FROM sys_menu WHERE menu_id BETWEEN 2012 AND 2024
ON CONFLICT (role_id, menu_id) DO NOTHING;

-- ========================================
-- 第五部分：验证结果
-- ========================================

-- 验证字典数据
SELECT '=== 字典类型 ===' AS info;
SELECT * FROM sys_dict_type WHERE dict_type = 'time_period_category';

SELECT '=== 字典数据 ===' AS info;
SELECT * FROM sys_dict_data WHERE dict_type = 'time_period_category' ORDER BY dict_sort;

-- 验证菜单数据
SELECT '=== 时段定义菜单 ===' AS info;
SELECT menu_id, menu_name, parent_id, perms, menu_type, visible
FROM sys_menu
WHERE menu_id BETWEEN 2012 AND 2024
ORDER BY menu_id;

-- 验证管理员权限
SELECT '=== 管理员权限 ===' AS info;
SELECT rm.role_id, m.menu_id, m.menu_name
FROM sys_role_menu rm
JOIN sys_menu m ON rm.menu_id = m.menu_id
WHERE rm.role_id = 1 AND m.menu_id BETWEEN 2012 AND 2024
ORDER BY m.menu_id;
