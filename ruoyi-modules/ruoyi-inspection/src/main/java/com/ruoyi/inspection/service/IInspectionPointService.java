package com.ruoyi.inspection.service;

import com.ruoyi.common.orm.core.page.TableDataInfo;
import com.ruoyi.common.orm.core.service.IBaseService;
import com.ruoyi.inspection.domain.InspectionPoint;
import com.ruoyi.inspection.domain.bo.InspectionPointBo;
import com.ruoyi.inspection.domain.bo.QrcodeBatchGenerateBo;
import com.ruoyi.inspection.domain.vo.InspectionPointVo;
import com.ruoyi.inspection.domain.vo.ImportResult;
import com.ruoyi.inspection.domain.vo.QrcodeBatchTaskVo;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 巡检点位Service接口
 *
 * @author James (Developer Agent)
 * @date 2025-11-10
 */
public interface IInspectionPointService extends IBaseService<InspectionPoint> {

    /**
     * 查询巡检点位分页列表（支持分页、筛选、排序）
     *
     * @param bo 查询参数
     * @return 巡检点位分页数据
     */
    TableDataInfo<InspectionPointVo> selectPointPage(InspectionPointBo bo);

    /**
     * 查询巡检点位列表（不分页）
     *
     * @param bo 查询参数
     * @return 巡检点位列表
     */
    List<InspectionPointVo> selectPointList(InspectionPointBo bo);

    /**
     * 根据ID查询巡检点位详情
     *
     * @param pointId 点位ID
     * @return 巡检点位详情
     */
    InspectionPointVo selectPointById(Long pointId);

    /**
     * 创建巡检点位
     * <p>执行以下校验：
     * <ul>
     *   <li>校验必填字段</li>
     *   <li>校验巡检点编号唯一性（同一租户、同一部门内）</li>
     *   <li>校验卡ID唯一性（同一租户内）</li>
     *   <li>校验卡ID格式（正则：^[A-F0-9]{8,16}$）</li>
     *   <li>校验经纬度格式和范围</li>
     * </ul>
     *
     * @param bo 巡检点位业务对象
     * @return 创建成功返回true
     */
    boolean insertPoint(InspectionPointBo bo);

    /**
     * 更新巡检点位
     * <p>执行以下校验：
     * <ul>
     *   <li>检查锁定状态（lock_count > 0 则禁止修改）</li>
     *   <li>使用乐观锁（version 字段）防止并发冲突</li>
     *   <li>校验巡检点编号唯一性（排除自身）</li>
     *   <li>校验卡ID唯一性（排除自身）</li>
     * </ul>
     *
     * @param bo 巡检点位业务对象
     * @return 更新成功返回true
     */
    boolean updatePoint(InspectionPointBo bo);

    /**
     * 删除巡检点位
     * <p>执行以下校验：
     * <ul>
     *   <li>检查是否绑定到巡检路线</li>
     *   <li>检查是否有未完成任务</li>
     *   <li>级联删除巡查项目</li>
     *   <li>使用乐观锁验证版本号</li>
     * </ul>
     *
     * @param pointIds 点位ID数组
     * @return 删除成功返回true
     */
    boolean deletePointByIds(Long[] pointIds);

    /**
     * 校验巡检点编号是否唯一
     * <p>同一租户、同一部门内唯一
     *
     * @param bo 巡检点位业务对象
     * @return 唯一返回true
     */
    boolean checkPointCodeUnique(InspectionPointBo bo);

    /**
     * 校验卡ID是否唯一
     * <p>同一租户内唯一
     *
     * @param bo 巡检点位业务对象
     * @return 唯一返回true
     */
    boolean checkCardIdUnique(InspectionPointBo bo);

    /**
     * 检查巡检点是否被锁定
     * <p>lock_count > 0 时返回true
     *
     * @param pointId 点位ID
     * @return 被锁定返回true
     */
    boolean checkPointLocked(Long pointId);

    /**
     * 根据部门ID统计巡检点数量
     * <p>用于删除部门时的检查
     *
     * @param deptId 部门ID
     * @return 巡检点数量
     */
    long countByDeptId(Long deptId);

    /**
     * 导出巡检点位数据到Excel
     *
     * @param bo 查询参数
     * @param response HTTP响应对象
     */
    void exportPoints(InspectionPointBo bo, HttpServletResponse response);

    /**
     * 下载巡检点位导入模板
     *
     * @param response HTTP响应对象
     */
    void downloadImportTemplate(HttpServletResponse response);

    /**
     * 导入巡检点位数据
     * <p>执行以下操作：
     * <ul>
     *   <li>读取Excel文件</li>
     *   <li>逐行校验数据（收集所有错误，不fail-fast）</li>
     *   <li>解析部门路径 → 部门ID</li>
     *   <li>校验唯一性（巡检点编号、卡ID）</li>
     *   <li>批量插入（每批500条）</li>
     * </ul>
     *
     * @param file 上传的Excel文件
     * @return 导入结果（成功数、失败数、错误列表）
     */
    ImportResult importPoints(MultipartFile file);

    /**
     * 导出导入失败的记录
     * <p>包含原始数据 + 错误信息列
     *
     * @param importResult 导入结果对象
     * @param response HTTP响应对象
     */
    void exportFailureRecords(ImportResult importResult, HttpServletResponse response);

    /**
     * 获取单个点位二维码(Base64编码)
     *
     * @param pointId 点位ID
     * @return Base64编码的二维码图片
     */
    String getQrcodeBase64(Long pointId);

    /**
     * 下载单个点位二维码PNG图片
     *
     * @param pointId 点位ID
     * @param response HTTP响应对象
     */
    void downloadQrcode(Long pointId, HttpServletResponse response);

    /**
     * 批量生成二维码
     *
     * @param bo 批量生成请求
     * @return 任务信息
     */
    QrcodeBatchTaskVo batchGenerateQrcode(QrcodeBatchGenerateBo bo);

    /**
     * 查询批量生成进度
     *
     * @param taskId 任务ID
     * @return 任务状态
     */
    QrcodeBatchTaskVo getTaskStatus(String taskId);

    /**
     * 搜索巡检点（用于路线配置）
     * <p>支持以下搜索条件：
     * <ul>
     *   <li>点位编号（模糊搜索）</li>
     *   <li>点位名称（模糊搜索）</li>
     *   <li>卡ID（精确搜索）</li>
     *   <li>卡编号（模糊搜索）</li>
     *   <li>设备类型（精确匹配）</li>
     *   <li>所属部门（精确匹配）</li>
     * </ul>
     * <p>搜索结果包含：
     * <ul>
     *   <li>基本信息（编号、名称、卡ID、设备类型等）</li>
     *   <li>部门名称（关联查询）</li>
     *   <li>设备类型标签（数据字典翻译）</li>
     *   <li>卡ID前8位（用于列表显示）</li>
     *   <li>是否已添加到路线（用于前端禁用）</li>
     * </ul>
     *
     * @param bo 搜索参数
     * @return 搜索结果（分页）
     */
    TableDataInfo<com.ruoyi.inspection.domain.vo.PointSearchVo> searchPoints(com.ruoyi.inspection.domain.bo.PointSearchBo bo);

}
