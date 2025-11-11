-- ====================================================================
-- Story 1.1: 用户登录与身份认证 - 数据库变更
-- ====================================================================
-- 变更日期: 2025-01-08
-- 变更说明: 添加用户工号、首次登录标记等字段
-- 作者: Claude (AI Assistant)
-- ====================================================================

-- 1. 添加用户工号字段（必需）
ALTER TABLE sys_user ADD COLUMN IF NOT EXISTS user_code VARCHAR(50);
COMMENT ON COLUMN sys_user.user_code IS '用户工号';

-- 创建唯一索引（允许NULL值，只对非NULL值进行唯一性约束）
DROP INDEX IF EXISTS idx_sys_user_user_code;
CREATE UNIQUE INDEX idx_sys_user_user_code ON sys_user(user_code) WHERE user_code IS NOT NULL;

-- 2. 添加首次登录标记（必需）
ALTER TABLE sys_user ADD COLUMN IF NOT EXISTS is_first_login CHAR(1) DEFAULT '1';
COMMENT ON COLUMN sys_user.is_first_login IS '是否首次登录（0否 1是）';

-- 3. 可选：添加审计字段（用于查询统计，不影响Redis锁定逻辑）
ALTER TABLE sys_user ADD COLUMN IF NOT EXISTS login_failure_count INT DEFAULT 0;
COMMENT ON COLUMN sys_user.login_failure_count IS '登录失败次数（仅用于审计查询）';

ALTER TABLE sys_user ADD COLUMN IF NOT EXISTS lock_until TIMESTAMP;
COMMENT ON COLUMN sys_user.lock_until IS '账号锁定截止时间（仅用于审计查询）';

-- 4. 更新现有用户的首次登录标记为0（已有用户视为已完成首次登录）
UPDATE sys_user SET is_first_login = '0' WHERE is_first_login IS NULL;

-- ====================================================================
-- 变更完成
-- ====================================================================
