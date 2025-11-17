-- =============================================
-- Epic 2 - Story 2.5: 巡检周期管理
-- 添加巡检周期类型数据字典
-- 作者: James (Developer Agent)
-- 日期: 2025-11-16
-- =============================================

-- 添加数据字典类型（如果不存在）
DO $$
DECLARE
    new_dict_id BIGINT;
    col_exists INTEGER;
BEGIN
    -- 检查是否已存在
    IF NOT EXISTS (SELECT 1 FROM sys_dict_type WHERE dict_type = 'inspection_cycle_type') THEN
        -- 检查dict_id字段是否存在
        SELECT COUNT(*) INTO col_exists
        FROM information_schema.columns
        WHERE table_name = 'sys_dict_type' AND column_name = 'dict_id';

        IF col_exists > 0 THEN
            SELECT COALESCE(MAX(dict_id), 0) + 1 INTO new_dict_id FROM sys_dict_type;
            INSERT INTO sys_dict_type (dict_id, dict_name, dict_type, create_by, create_time, update_by, update_time, remark)
            VALUES (new_dict_id, '巡检周期类型', 'inspection_cycle_type', 1, CURRENT_TIMESTAMP, 1, CURRENT_TIMESTAMP, '用于定义巡检周期的执行频率类型');
        ELSE
            INSERT INTO sys_dict_type (dict_name, dict_type, create_by, create_time, update_by, update_time, remark)
            VALUES ('巡检周期类型', 'inspection_cycle_type', 1, CURRENT_TIMESTAMP, 1, CURRENT_TIMESTAMP, '用于定义巡检周期的执行频率类型');
        END IF;
    END IF;
END $$;

-- 添加数据字典数据
DO $$
DECLARE
    next_code BIGINT;
BEGIN
    -- 获取下一个dict_code
    SELECT COALESCE(MAX(dict_code), 0) + 100 INTO next_code FROM sys_dict_data;

    -- 插入每日
    IF NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE dict_type = 'inspection_cycle_type' AND dict_value = 'DAILY') THEN
        INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark)
        VALUES (next_code, 1, '每日', 'DAILY', 'inspection_cycle_type', '', '', 'Y', 1, CURRENT_TIMESTAMP, 1, CURRENT_TIMESTAMP, '每天固定时段执行');
        next_code := next_code + 1;
    END IF;

    -- 插入每周
    IF NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE dict_type = 'inspection_cycle_type' AND dict_value = 'WEEKLY') THEN
        INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark)
        VALUES (next_code, 2, '每周', 'WEEKLY', 'inspection_cycle_type', '', '', 'N', 1, CURRENT_TIMESTAMP, 1, CURRENT_TIMESTAMP, '每周指定星期几执行');
        next_code := next_code + 1;
    END IF;

    -- 插入每月
    IF NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE dict_type = 'inspection_cycle_type' AND dict_value = 'MONTHLY') THEN
        INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark)
        VALUES (next_code, 3, '每月', 'MONTHLY', 'inspection_cycle_type', '', '', 'N', 1, CURRENT_TIMESTAMP, 1, CURRENT_TIMESTAMP, '每月指定日期执行');
        next_code := next_code + 1;
    END IF;

    -- 插入每年
    IF NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE dict_type = 'inspection_cycle_type' AND dict_value = 'YEARLY') THEN
        INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark)
        VALUES (next_code, 4, '每年', 'YEARLY', 'inspection_cycle_type', '', '', 'N', 1, CURRENT_TIMESTAMP, 1, CURRENT_TIMESTAMP, '每年指定月份和日期执行');
        next_code := next_code + 1;
    END IF;

    -- 插入临时
    IF NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE dict_type = 'inspection_cycle_type' AND dict_value = 'AD_HOC') THEN
        INSERT INTO sys_dict_data (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_by, create_time, update_by, update_time, remark)
        VALUES (next_code, 5, '临时', 'AD_HOC', 'inspection_cycle_type', '', '', 'N', 1, CURRENT_TIMESTAMP, 1, CURRENT_TIMESTAMP, '一次性任务，指定具体日期执行');
    END IF;
END $$;
