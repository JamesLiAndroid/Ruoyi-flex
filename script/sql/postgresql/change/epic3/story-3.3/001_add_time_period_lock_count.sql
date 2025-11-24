-- =============================================
-- Epic 3 - Story 3.3: 配置锁定机制
-- 为时段定义表添加lock_count字段
-- 作者: James (Developer Agent)
-- 日期: 2025-11-21
-- =============================================

-- 检查字段是否存在
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name = 'inspection_time_period'
        AND column_name = 'lock_count'
    ) THEN
        -- 添加lock_count字段
        ALTER TABLE inspection_time_period
            ADD COLUMN lock_count INT NOT NULL DEFAULT 0;

        -- 添加注释
        COMMENT ON COLUMN inspection_time_period.lock_count IS '锁定计数器（记录有多少条路线正在使用该时段配置）';

        -- 创建索引
        CREATE INDEX idx_period_lock_count ON inspection_time_period(lock_count);

        RAISE NOTICE '已成功为inspection_time_period表添加lock_count字段和索引';
    ELSE
        RAISE NOTICE 'inspection_time_period表已存在lock_count字段，跳过';
    END IF;
END $$;
