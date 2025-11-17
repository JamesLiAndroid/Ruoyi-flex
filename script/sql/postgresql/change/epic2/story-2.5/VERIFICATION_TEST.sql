-- =============================================
-- 验证 remark 字段修复的完整测试脚本
-- =============================================

-- 1. 检查数据库表结构
SELECT column_name, data_type, character_maximum_length
FROM information_schema.columns
WHERE table_name = 'inspection_cycle'
  AND column_name = 'remark';
-- 期望结果：应该显示 remark 列，类型为 character varying，长度为 500

-- 2. 查看现有数据的 remark 值
SELECT cycle_id, cycle_name, remark
FROM inspection_cycle
WHERE is_deleted = 0
ORDER BY cycle_id;
-- 期望结果：应该能看到 remark 列的值

-- 3. 更新测试数据（给第一条记录添加测试备注）
UPDATE inspection_cycle
SET remark = '【测试备注】这是修复后的备注信息 - ' || NOW()::text,
    update_time = NOW()
WHERE cycle_id = (
    SELECT cycle_id
    FROM inspection_cycle
    WHERE is_deleted = 0
    ORDER BY cycle_id
    LIMIT 1
);

-- 4. 确认更新成功
SELECT cycle_id, cycle_name, remark, update_time
FROM inspection_cycle
WHERE is_deleted = 0
  AND remark LIKE '%测试备注%'
ORDER BY update_time DESC;
-- 期望结果：应该看到刚才更新的记录，remark 字段有值

-- 5. 清理测试数据（可选）
-- 如果想恢复原始数据，取消下面的注释
-- UPDATE inspection_cycle
-- SET remark = '周期备注：' || cycle_name,
--     update_time = NOW()
-- WHERE is_deleted = 0;

-- =============================================
-- 后端 API 测试说明
-- =============================================
-- 在浏览器中测试：
-- 1. 打开开发者工具（F12）
-- 2. 进入 Network 标签
-- 3. 访问周期详情接口：GET /inspection/cycle/1
-- 4. 查看 Response，确认 data.remark 字段有值

-- =============================================
-- 前端测试说明
-- =============================================
-- 1. 访问周期管理页面
-- 2. 点击任意记录的"详情"按钮
-- 3. 在详情对话框中查看"备注"字段
-- 4. 应该能看到备注内容而不是 "-" 或空白

-- 5. 测试新增功能：
--    - 点击"新增"按钮
--    - 填写表单，在"备注"框输入：新增测试备注
--    - 保存后，点击详情查看
--    - 确认备注正确保存和显示

-- 6. 测试修改功能：
--    - 点击某条记录的"修改"按钮
--    - 修改备注为：修改后的备注内容
--    - 保存后，点击详情查看
--    - 确认备注已更新
