-- =====================================================
-- Story 4.1: 移动端通信配置与登录 - 客户端配置
-- =====================================================
-- 说明：
-- 1. 当前前端已配置使用 'app' 客户端（已存在）
-- 2. 如果将来需要独立的移动端客户端，可以执行此脚本
-- =====================================================

-- 检查是否已存在 mobile-app 客户端
DO $$
BEGIN
    -- 如果不存在 mobile-app 客户端，则插入
    IF NOT EXISTS (SELECT 1 FROM sys_client WHERE client_id = 'mobile-app') THEN
        INSERT INTO sys_client (
            client_key,
            client_id,
            client_secret,
            grant_type,
            device_type,
            active_timeout,
            timeout,
            status,
            del_flag,
            create_dept,
            create_by,
            create_time,
            update_by,
            update_time
        ) VALUES (
            'e5cd7e4891bf95d1d19206ce24a7b3ff',  -- client_key (唯一标识)
            'mobile-app',                          -- client_id (客户端ID)
            'mobile123',                           -- client_secret (客户端密钥)
            'password',                            -- grant_type (支持密码认证)
            'mobile',                              -- device_type (移动端)
            1800,                                  -- active_timeout (活跃超时30分钟)
            604800,                                -- timeout (会话超时7天)
            0,                                     -- status (0=正常)
            0,                                     -- del_flag (0=未删除)
            103,                                   -- create_dept (创建部门)
            1,                                     -- create_by (创建人)
            now(),                                 -- create_time
            1,                                     -- update_by
            now()                                  -- update_time
        );

        RAISE NOTICE '✅ 移动端客户端配置已添加: mobile-app';
    ELSE
        RAISE NOTICE '⚠️  移动端客户端已存在: mobile-app';
    END IF;
END $$;

-- 验证客户端配置
SELECT
    client_id AS "客户端ID",
    client_secret AS "客户端密钥",
    grant_type AS "授权类型",
    device_type AS "设备类型",
    CASE status WHEN 0 THEN '正常' ELSE '停用' END AS "状态"
FROM sys_client
WHERE client_id IN ('mobile-app', 'app', 'pc')
ORDER BY client_id;
