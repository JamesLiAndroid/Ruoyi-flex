-- =============================================
-- Epic 3 - Story 3.2: 路线点位搜索功能
-- 插入设备类型数据字典
-- 作者: James (Developer Agent)
-- 日期: 2025-11-20
-- =============================================

-- 插入字典类型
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
    1010,  -- 手动指定ID，从1010开始避免冲突
    '设备类型',
    'device_type',
    1,  -- tenant_id
    0,  -- version
    1,  -- create_by (admin)
    CURRENT_TIMESTAMP,
    1,  -- update_by (admin)
    CURRENT_TIMESTAMP,
    '巡检点设备类型字典'
);

-- 插入字典数据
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
(1011, 1, '变压器', 'transformer', 'device_type', 1, 0, 1, CURRENT_TIMESTAMP, 1, CURRENT_TIMESTAMP, '变压器设备'),
(1012, 2, '配电柜', 'distribution_cabinet', 'device_type', 1, 0, 1, CURRENT_TIMESTAMP, 1, CURRENT_TIMESTAMP, '配电柜设备'),
(1013, 3, '水泵', 'water_pump', 'device_type', 1, 0, 1, CURRENT_TIMESTAMP, 1, CURRENT_TIMESTAMP, '水泵设备'),
(1014, 4, '开关柜', 'switchgear', 'device_type', 1, 0, 1, CURRENT_TIMESTAMP, 1, CURRENT_TIMESTAMP, '开关柜设备'),
(1015, 5, '消防设备', 'fire_equipment', 'device_type', 1, 0, 1, CURRENT_TIMESTAMP, 1, CURRENT_TIMESTAMP, '消防设备'),
(1016, 6, '空调设备', 'air_conditioner', 'device_type', 1, 0, 1, CURRENT_TIMESTAMP, 1, CURRENT_TIMESTAMP, '空调设备'),
(1017, 7, '照明设备', 'lighting', 'device_type', 1, 0, 1, CURRENT_TIMESTAMP, 1, CURRENT_TIMESTAMP, '照明设备'),
(1018, 8, '其他', 'other', 'device_type', 1, 0, 1, CURRENT_TIMESTAMP, 1, CURRENT_TIMESTAMP, '其他设备');

-- 验证插入结果
-- SELECT * FROM sys_dict_type WHERE dict_type = 'device_type';
-- SELECT * FROM sys_dict_data WHERE dict_type = 'device_type' ORDER BY dict_sort;
