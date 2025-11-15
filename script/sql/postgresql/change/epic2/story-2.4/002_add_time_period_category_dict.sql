-- =============================================
-- Epic 2 - Story 2.4: 时段定义管理
-- 添加时段类别数据字典
-- 作者: James (Developer Agent)
-- 日期: 2025-11-13
-- =============================================

-- 插入时段类别字典类型
-- 使用手动指定的ID，避免序列依赖问题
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
    1000,  -- 手动指定ID，从1000开始避免冲突
    '时段类别',
    'time_period_category',
    1,  -- tenant_id
    0,  -- version
    1,  -- create_by (admin)
    CURRENT_TIMESTAMP,
    1,  -- update_by (admin)
    CURRENT_TIMESTAMP,
    '巡检时段类别字典'
);

-- 插入时段类别字典数据
-- 使用手动指定的ID，避免序列依赖问题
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
-- 三班倒
(1001, 1, '三班倒', 'THREE_SHIFT', 'time_period_category', 1, 0, 1, CURRENT_TIMESTAMP, 1, CURRENT_TIMESTAMP, '建议配置3个时段（早班、中班、晚班）'),
-- 两班倒
(1002, 2, '两班倒', 'TWO_SHIFT', 'time_period_category', 1, 0, 1, CURRENT_TIMESTAMP, 1, CURRENT_TIMESTAMP, '建议配置2个时段（白班、夜班）'),
-- 24小时
(1003, 3, '24小时', 'FULL_DAY', 'time_period_category', 1, 0, 1, CURRENT_TIMESTAMP, 1, CURRENT_TIMESTAMP, '建议配置12或24个时段'),
-- 单班
(1004, 4, '单班', 'SINGLE_SHIFT', 'time_period_category', 1, 0, 1, CURRENT_TIMESTAMP, 1, CURRENT_TIMESTAMP, '建议配置1个时段');

-- 验证插入结果
-- SELECT * FROM sys_dict_type WHERE dict_type = 'time_period_category';
-- SELECT * FROM sys_dict_data WHERE dict_type = 'time_period_category' ORDER BY dict_sort;