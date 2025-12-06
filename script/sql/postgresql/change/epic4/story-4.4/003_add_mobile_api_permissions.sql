-- =============================================
-- Epic 4 - Story 4.4: 强制拍照与巡查项目填写
-- 添加移动端巡检记录提交相关权限
-- 作者: James (Developer Agent)
-- 日期: 2025-11-26
-- =============================================

-- 注意:移动端API使用@SaIgnore注解,无需权限验证
-- 本文件仅作为文档记录,说明Story 4.4新增的API接口

-- =============================================
-- 新增API接口列表
-- =============================================
/*
1. POST /api/mobile/inspection-records
   - 功能:提交巡检记录
   - 权限:无需验证(移动端API)
   - 请求参数:InspectionRecordBo

2. POST /api/mobile/inspection-item-results
   - 功能:批量提交巡查项目填写结果
   - 权限:无需验证(移动端API)
   - 请求参数:List<InspectionItemResultBo>

3. PUT /api/mobile/inspection-records/{recordId}/complete
   - 功能:完成当前点位
   - 权限:无需验证(移动端API)
   - 请求参数:recordId(路径参数)

4. GET /api/mobile/inspection-items/{pointId}
   - 功能:获取点位的巡查项目列表
   - 权限:无需验证(移动端API)
   - 请求参数:pointId(路径参数)
*/

-- =============================================
-- 备注
-- =============================================
/*
移动端API统一使用@SaIgnore注解跳过权限验证,原因:
1. 移动端用户通过设备和Token认证,不需要细粒度的权限控制
2. 简化移动端开发和调试
3. 移动端API已通过CORS和Token进行安全控制

如果未来需要添加权限控制,可参考以下SQL添加菜单和权限:

-- 添加移动端巡检菜单(示例)
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES ('移动端巡检', 0, 10, 'mobile-inspection', NULL, 1, 0, 'M', '0', '0', NULL, 'phone', 1, NOW(), 1, NOW(), '移动端巡检功能');

-- 添加巡检记录提交权限(示例)
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
VALUES ('提交巡检记录', (SELECT menu_id FROM sys_menu WHERE menu_name = '移动端巡检'), 1, '#', '', 1, 0, 'F', '0', '0', 'mobile:inspection:record:add', '#', 1, NOW(), 1, NOW(), '');
*/
