package com.ruoyi.inspection.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.write.style.column.LongestMatchColumnWidthStyleStrategy;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.MapstructUtils;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.orm.core.page.PageQuery;
import com.ruoyi.common.orm.core.page.TableDataInfo;
import com.ruoyi.common.orm.core.service.impl.BaseServiceImpl;
import com.ruoyi.common.security.utils.LoginHelper;
import com.ruoyi.inspection.domain.InspectionPoint;
import com.ruoyi.inspection.domain.bo.InspectionPointBo;
import com.ruoyi.inspection.domain.bo.QrcodeBatchGenerateBo;
import com.ruoyi.inspection.domain.excel.InspectionPointExcelDto;
import com.ruoyi.inspection.domain.vo.ImportResult;
import com.ruoyi.inspection.domain.vo.InspectionPointVo;
import com.ruoyi.inspection.domain.vo.QrcodeBatchTaskVo;
import com.ruoyi.inspection.mapper.InspectionPointMapper;
import com.ruoyi.inspection.service.IInspectionPointService;
import com.ruoyi.inspection.util.InspectionPointImportValidator;
import com.ruoyi.inspection.util.PdfTemplateUtils;
import com.ruoyi.inspection.util.QrcodeUtils;
import com.ruoyi.common.core.utils.file.FileUtils;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.awt.image.BufferedImage;

import static com.ruoyi.inspection.domain.table.InspectionPointTableDef.INSPECTION_POINT;
import java.io.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * 巡检点位Service实现类
 *
 * @author James (Developer Agent)
 * @date 2025-11-10
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class InspectionPointServiceImpl extends BaseServiceImpl<InspectionPointMapper, InspectionPoint> implements IInspectionPointService {

    @Resource
    private InspectionPointMapper inspectionPointMapper;

    @Resource
    private InspectionPointImportValidator importValidator;

    @Resource
    private QrcodeUtils qrcodeUtils;

    @Resource
    private PdfTemplateUtils pdfTemplateUtils;

    // 任务状态缓存
    private final Map<String, QrcodeBatchTaskVo> taskCache = new ConcurrentHashMap<>();

    @Override
    public QueryWrapper query() {
        return super.query();
    }

    /**
     * 根据查询条件构建QueryWrapper
     *
     * @param bo 查询参数
     * @return QueryWrapper
     */
    private QueryWrapper buildQueryWrapper(InspectionPointBo bo) {
        QueryWrapper queryWrapper = super.buildBaseQueryWrapper();

        // TODO: 部门树递归查询问题 - 需要实现点击上级部门时查询该部门及其所有下属部门的数据
        // 当前实现只查询选中的部门，不包含下属部门
        // 问题：不能引入ruoyi-system模块依赖，需要找到其他方式实现部门层级查询
        if (ObjectUtil.isNotNull(bo.getDeptId())) {
            queryWrapper.and("dept_id = {0}", bo.getDeptId());
        }
        if (StrUtil.isNotBlank(bo.getPointCode())) {
            queryWrapper.and("point_code LIKE {0}", "%" + bo.getPointCode() + "%");
        }
        if (StrUtil.isNotBlank(bo.getPointName())) {
            queryWrapper.and("point_name LIKE {0}", "%" + bo.getPointName() + "%");
        }
        if (StrUtil.isNotBlank(bo.getCardId())) {
            queryWrapper.and("card_id LIKE {0}", "%" + bo.getCardId() + "%");
        }
        if (StrUtil.isNotBlank(bo.getRegion())) {
            queryWrapper.and("region = {0}", bo.getRegion());
        }
        if (ObjectUtil.isNotNull(bo.getStatus())) {
            queryWrapper.and("status = {0}", bo.getStatus());
        }
        queryWrapper.orderBy("create_time DESC");

        return queryWrapper;
    }

    /**
     * 查询巡检点位分页列表（支持分页、筛选、排序）
     *
     * @param bo 查询参数
     * @return 巡检点位分页数据
     */
    @Override
    public TableDataInfo<InspectionPointVo> selectPointPage(InspectionPointBo bo) {
        // 构建查询条件
        QueryWrapper queryWrapper = buildQueryWrapper(bo);
        // 使用pageAs方法进行分页查询，PageQuery.build()自动从请求中获取分页参数
        Page<InspectionPointVo> page = this.pageAs(PageQuery.build(), queryWrapper, InspectionPointVo.class);
        return TableDataInfo.build(page);
    }

    /**
     * 查询巡检点位列表（不分页）
     *
     * @param bo 查询参数
     * @return 巡检点位列表
     */
    @Override
    public List<InspectionPointVo> selectPointList(InspectionPointBo bo) {
        // 构建查询条件
        QueryWrapper queryWrapper = buildQueryWrapper(bo);
        // 使用listAs方法进行查询并自动转换为Vo
        return this.listAs(queryWrapper, InspectionPointVo.class);
    }

    /**
     * 根据ID查询巡检点位详情
     *
     * @param pointId 点位ID
     * @return 巡检点位详情
     */
    @Override
    public InspectionPointVo selectPointById(Long pointId) {
        InspectionPoint point = this.getById(pointId);
        if (ObjectUtil.isNull(point)) {
            throw new ServiceException("巡检点位不存在");
        }

        return MapstructUtils.convert(point, InspectionPointVo.class);
    }

    /**
     * 创建巡检点位
     *
     * @param bo 巡检点位业务对象
     * @return 创建成功返回true
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertPoint(InspectionPointBo bo) {
        // 1. 校验巡检点编号唯一性（同一租户、同一部门内）
        if (!checkPointCodeUnique(bo)) {
            throw new ServiceException("该部门下已存在相同编号的巡检点：" + bo.getPointCode());
        }

        // 2. 校验卡ID唯一性（同一租户内）
        if (!checkCardIdUnique(bo)) {
            throw new ServiceException("该卡ID已被其他巡检点使用：" + bo.getCardId());
        }

        // 3. 校验经纬度成对性（必须同时填写或同时为空）
        if ((bo.getLongitude() != null && bo.getLatitude() == null) ||
            (bo.getLongitude() == null && bo.getLatitude() != null)) {
            throw new ServiceException("经纬度必须同时填写或同时为空");
        }

        // 4. 转换为实体并保存
        InspectionPoint point = MapstructUtils.convert(bo, InspectionPoint.class);

        // 5. 设置初始状态
        if (ObjectUtil.isNull(point.getStatus())) {
            point.setStatus(0); // 默认正常状态
        }
        if (ObjectUtil.isNull(point.getLockCount())) {
            point.setLockCount(0); // 默认未锁定
        }

        // 6. 保存（BaseEntity会自动填充tenant_id、version、create_time、create_by等字段）
        return this.save(point);
    }

    /**
     * 更新巡检点位
     *
     * @param bo 巡检点位业务对象
     * @return 更新成功返回true
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updatePoint(InspectionPointBo bo) {
        // 1. 检查点位是否存在
        InspectionPoint existPoint = this.getById(bo.getPointId());
        if (ObjectUtil.isNull(existPoint)) {
            throw new ServiceException("巡检点位不存在");
        }

        // 2. 检查锁定状态（lock_count > 0 则禁止修改）
        if (checkPointLocked(bo.getPointId())) {
            int lockCount = existPoint.getLockCount();
            throw new ServiceException("该巡检点已生成任务（" + lockCount + "个未完成），暂时无法修改");
        }

        // 3. 校验巡检点编号唯一性（排除自身）
        if (!checkPointCodeUnique(bo)) {
            throw new ServiceException("该部门下已存在相同编号的巡检点：" + bo.getPointCode());
        }

        // 4. 校验卡ID唯一性（排除自身）
        if (!checkCardIdUnique(bo)) {
            throw new ServiceException("该卡ID已被其他巡检点使用：" + bo.getCardId());
        }

        // 5. 校验经纬度成对性
        if ((bo.getLongitude() != null && bo.getLatitude() == null) ||
            (bo.getLongitude() == null && bo.getLatitude() != null)) {
            throw new ServiceException("经纬度必须同时填写或同时为空");
        }

        // 6. 转换为实体并更新
        InspectionPoint point = MapstructUtils.convert(bo, InspectionPoint.class);

        // 7. 保留lock_count字段（不允许通过更新接口修改）
        point.setLockCount(existPoint.getLockCount());

        // 8. 更新（MyBatis-Flex会自动处理乐观锁version字段）
        boolean updated = this.updateById(point);
        if (!updated) {
            throw new ServiceException("数据已被他人修改，请刷新页面后重试");
        }

        return true;
    }

    /**
     * 批量删除巡检点位
     *
     * @param pointIds 点位ID数组
     * @return 删除成功返回true
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deletePointByIds(Long[] pointIds) {
        if (ObjectUtil.isEmpty(pointIds)) {
            throw new ServiceException("请选择要删除的巡检点");
        }

        // 逐个删除（以便执行完整的业务校验）
        for (Long pointId : pointIds) {
            // 1. 检查点位是否存在
            InspectionPoint point = this.getById(pointId);
            if (ObjectUtil.isNull(point)) {
                continue; // 跳过不存在的记录
            }

            // 2. 检查锁定状态（有未完成任务则禁止删除）
            if (checkPointLocked(pointId)) {
                int lockCount = point.getLockCount();
                throw new ServiceException("巡检点【" + point.getPointName() + "】已生成任务（" + lockCount + "个未完成），暂时无法删除");
            }

            // 3. TODO: 检查是否绑定到巡检路线（Epic 2其他Story实现后启用）
            // if (routePointService.countByPointId(pointId) > 0) {
            //     throw new ServiceException("巡检点【" + point.getPointName() + "】已绑定到路线，请先从路线中移除");
            // }

            // 4. TODO: 级联删除巡查项目（Epic 2其他Story实现后启用）
            // inspectionItemService.deleteByPointId(pointId);

            // 5. 删除点位（逻辑删除，设置del_flag=1）
            this.removeById(pointId);
        }

        return true;
    }

    /**
     * 校验巡检点编号是否唯一
     * <p>同一租户、同一部门内唯一
     *
     * @param bo 巡检点位业务对象
     * @return 唯一返回true
     */
    @Override
    public boolean checkPointCodeUnique(InspectionPointBo bo) {
        // 使用query()方法和QueryChain API，会自动添加租户ID和逻辑删除条件
        QueryWrapper queryWrapper = query()
            .where(INSPECTION_POINT.DEPT_ID.eq(bo.getDeptId()))
            .and(INSPECTION_POINT.POINT_CODE.eq(bo.getPointCode()));

        // 更新时排除自身
        if (ObjectUtil.isNotNull(bo.getPointId())) {
            queryWrapper.and(INSPECTION_POINT.POINT_ID.ne(bo.getPointId()));
        }

        return this.count(queryWrapper) == 0;
    }

    /**
     * 校验卡ID是否唯一
     * <p>同一租户内唯一
     *
     * @param bo 巡检点位业务对象
     * @return 唯一返回true
     */
    @Override
    public boolean checkCardIdUnique(InspectionPointBo bo) {
        // 使用query()方法和QueryChain API，会自动添加租户ID和逻辑删除条件
        QueryWrapper queryWrapper = query()
            .where(INSPECTION_POINT.CARD_ID.eq(bo.getCardId()));

        // 更新时排除自身
        if (ObjectUtil.isNotNull(bo.getPointId())) {
            queryWrapper.and(INSPECTION_POINT.POINT_ID.ne(bo.getPointId()));
        }

        return this.count(queryWrapper) == 0;
    }

    /**
     * 检查巡检点是否被锁定
     * <p>lock_count > 0 时返回true
     *
     * @param pointId 点位ID
     * @return 被锁定返回true
     */
    @Override
    public boolean checkPointLocked(Long pointId) {
        InspectionPoint point = this.getById(pointId);
        if (ObjectUtil.isNull(point)) {
            return false;
        }
        return ObjectUtil.isNotNull(point.getLockCount()) && point.getLockCount() > 0;
    }

    /**
     * 根据部门ID统计巡检点数量
     * <p>用于删除部门时的检查
     *
     * @param deptId 部门ID
     * @return 巡检点数量
     */
    @Override
    public long countByDeptId(Long deptId) {
        QueryWrapper queryWrapper = QueryWrapper.create()
            .where("dept_id = {0}", deptId);

        return this.count(queryWrapper);
    }

    /**
     * 导出巡检点位数据到Excel
     *
     * @param bo 查询参数
     * @param response HTTP响应对象
     */
    @Override
    public void exportPoints(InspectionPointBo bo, HttpServletResponse response) {
        try {
            // 1. 查询数据（使用mf模式）
            QueryWrapper queryWrapper = buildQueryWrapper(bo);
            List<InspectionPointVo> list = this.listAs(queryWrapper, InspectionPointVo.class);

            // 2. 转换为Excel DTO
            List<InspectionPointExcelDto> excelList = MapstructUtils.convert(list, InspectionPointExcelDto.class);

            // 3. 填充部门名称（从deptId查询部门路径）
            for (int i = 0; i < list.size(); i++) {
                InspectionPointVo vo = list.get(i);
                InspectionPointExcelDto dto = excelList.get(i);
                // TODO: 查询部门路径（如：生产部/车间A）
                // 当前简化处理：直接使用deptName字段
                dto.setDeptName(vo.getDeptName() != null ? vo.getDeptName() : "");
            }

            // 4. 生成Excel文件（使用EasyExcel）
            String fileName = URLEncoder.encode("巡检点导出_" + DateUtils.dateTimeNow(), StandardCharsets.UTF_8);
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");

            EasyExcel.write(response.getOutputStream(), InspectionPointExcelDto.class)
                .sheet("巡检点数据")
                .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy())
                .doWrite(excelList);

        } catch (IOException e) {
            log.error("导出巡检点数据失败", e);
            throw new ServiceException("导出失败：" + e.getMessage());
        }
    }

    /**
     * 下载巡检点位导入模板
     *
     * @param response HTTP响应对象
     */
    @Override
    public void downloadImportTemplate(HttpServletResponse response) {
        try {
            // 1. 创建示例数据（第2行）
            List<InspectionPointExcelDto> templateData = new ArrayList<>();
            InspectionPointExcelDto example = new InspectionPointExcelDto();
            example.setPointCode("XJ001");
            example.setPointName("车间入口巡检点");
            example.setCardId("A1B2C3D4");
            example.setCardCode("CARD001");
            example.setDeptName("生产部/车间A");
            example.setLongitude(null);
            example.setLatitude(null);
            example.setRegion("一楼");
            example.setLocation("车间入口处");
            example.setRemark("示例数据，请删除后填写实际数据");
            templateData.add(example);

            // 2. 生成模板文件
            String fileName = URLEncoder.encode("巡检点导入模板", StandardCharsets.UTF_8);
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");

            EasyExcel.write(response.getOutputStream(), InspectionPointExcelDto.class)
                .sheet("巡检点数据")
                .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy())
                .doWrite(templateData);

        } catch (IOException e) {
            log.error("下载导入模板失败", e);
            throw new ServiceException("下载模板失败：" + e.getMessage());
        }
    }

    /**
     * 导入巡检点位数据
     *
     * @param file 上传的Excel文件
     * @return 导入结果（成功数、失败数、错误列表）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ImportResult importPoints(MultipartFile file) {
        ImportResult result = new ImportResult();
        List<InspectionPoint> insertList = new ArrayList<>();
        Long tenantId = LoginHelper.getTenantId();
        Long currentUserId = LoginHelper.getUserId();

        try {
            // 1. 使用EasyExcel读取文件
            List<InspectionPointExcelDto> excelList = EasyExcel.read(file.getInputStream())
                .head(InspectionPointExcelDto.class)
                .sheet()
                .doReadSync();

            if (excelList == null || excelList.isEmpty()) {
                throw new ServiceException("Excel文件为空，请填写数据后重新上传");
            }

            // 2. 逐行校验（收集所有错误，不fail-fast）
            for (int i = 0; i < excelList.size(); i++) {
                int row = i + 3; // 第1行标题，第2行示例，第3行起是数据
                InspectionPointExcelDto dto = excelList.get(i);

                try {
                    // 校验必填字段
                    importValidator.validateRequired(dto, row);

                    // 校验卡ID格式
                    importValidator.validateCardId(dto.getCardId(), row);

                    // 校验经纬度
                    importValidator.validateCoordinates(dto.getLongitude(), dto.getLatitude(), row);

                    // 解析部门名称 → 部门ID
                    Long deptId = importValidator.parseDeptName(dto.getDeptName(), tenantId, row);

                    // 校验唯一性
                    importValidator.checkPointCodeUnique(dto.getPointCode(), deptId, tenantId, row);
                    importValidator.checkCardIdUnique(dto.getCardId(), tenantId, row);

                    // 转换为实体
                    InspectionPoint point = convertToEntity(dto, deptId, tenantId, currentUserId);
                    insertList.add(point);

                } catch (InspectionPointImportValidator.ValidationException e) {
                    result.addError(row, e.getField(), e.getMessage());
                }
            }

            // 3. 批量插入（使用mf模式，每批500条）
            if (!insertList.isEmpty()) {
                this.saveBatch(insertList, 500);
                result.setSuccessCount(insertList.size());
            }

        } catch (IOException e) {
            log.error("读取Excel文件失败", e);
            throw new ServiceException("文件读取失败：" + e.getMessage());
        }

        return result;
    }

    /**
     * 导出导入失败的记录
     *
     * @param importResult 导入结果对象
     * @param response HTTP响应对象
     */
    @Override
    public void exportFailureRecords(ImportResult importResult, HttpServletResponse response) {
        try {
            if (importResult == null || !importResult.hasErrors()) {
                throw new ServiceException("没有失败记录可导出");
            }

            // 1. 构建失败记录数据（原始数据 + 错误信息）
            List<InspectionPointExcelDto> failureList = new ArrayList<>();
            for (ImportResult.ImportError error : importResult.getErrors()) {
                InspectionPointExcelDto dto = (InspectionPointExcelDto) error.getOriginalData();
                if (dto != null) {
                    // 将错误信息添加到备注字段
                    String originalRemark = dto.getRemark() != null ? dto.getRemark() : "";
                    dto.setRemark(originalRemark + " [错误：" + error.getMessage() + "]");
                    failureList.add(dto);
                }
            }

            // 2. 生成Excel文件
            String fileName = URLEncoder.encode("巡检点导入失败记录_" + DateUtils.dateTimeNow(), StandardCharsets.UTF_8);
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");

            EasyExcel.write(response.getOutputStream(), InspectionPointExcelDto.class)
                .sheet("失败记录")
                .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy())
                .doWrite(failureList);

        } catch (IOException e) {
            log.error("导出失败记录失败", e);
            throw new ServiceException("导出失败：" + e.getMessage());
        }
    }

    /**
     * 将Excel DTO转换为实体对象
     *
     * @param dto Excel数据行
     * @param deptId 部门ID
     * @param tenantId 租户ID
     * @param currentUserId 当前用户ID
     * @return 巡检点实体
     */
    private InspectionPoint convertToEntity(InspectionPointExcelDto dto, Long deptId, Long tenantId, Long currentUserId) {
        InspectionPoint point = new InspectionPoint();
        point.setPointCode(dto.getPointCode());
        point.setPointName(dto.getPointName());
        point.setCardId(dto.getCardId());
        point.setCardCode(dto.getCardCode());
        point.setDeptId(deptId);
        point.setLongitude(dto.getLongitude());
        point.setLatitude(dto.getLatitude());
        point.setRegion(dto.getRegion());
        point.setLocation(dto.getLocation());
        point.setRemark(dto.getRemark());
        point.setStatus(0); // 默认正常状态
        point.setLockCount(0); // 默认未锁定
        // BaseEntity字段会自动填充：tenant_id, version, create_time, create_by等
        return point;
    }

    /**
     * 获取单个点位二维码(Base64编码)
     */
    @Override
    public String getQrcodeBase64(Long pointId) {
        // 1. 查询点位是否存在
        InspectionPoint point = this.getById(pointId);
        if (ObjectUtil.isNull(point)) {
            throw new ServiceException("巡检点不存在");
        }

        try {
            // 2. 生成二维码内容
            String qrcodeContent = qrcodeUtils.generateQrcodeContent(point);

            // 3. 生成二维码图片
            BufferedImage qrcodeImage = qrcodeUtils.generateQrcode(qrcodeContent);

            // 4. 返回Base64编码
            return qrcodeUtils.imageToBase64(qrcodeImage);

        } catch (Exception e) {
            log.error("生成二维码失败", e);
            throw new ServiceException("生成二维码失败：" + e.getMessage());
        }
    }

    /**
     * 下载单个点位二维码PNG图片
     */
    @Override
    public void downloadQrcode(Long pointId, HttpServletResponse response) {
        InspectionPoint point = this.getById(pointId);
        if (ObjectUtil.isNull(point)) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        try {
            String qrcodeContent = qrcodeUtils.generateQrcodeContent(point);
            BufferedImage qrcodeImage = qrcodeUtils.generateQrcode(qrcodeContent);
            String fileName = "点位二维码_" + point.getPointCode() + "_" + DateUtils.dateTimeNow() + ".png";

            response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
            FileUtils.setAttachmentResponseHeader(response, fileName);
            javax.imageio.ImageIO.write(qrcodeImage, "PNG", response.getOutputStream());

        } catch (Exception e) {
            log.error("下载二维码失败", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * 批量生成二维码
     */
    @Override
    public QrcodeBatchTaskVo batchGenerateQrcode(QrcodeBatchGenerateBo bo) {
        // 1. 创建任务
        String taskId = "task_" + System.currentTimeMillis();
        QrcodeBatchTaskVo task = new QrcodeBatchTaskVo();
        task.setTaskId(taskId);
        task.setStatus("processing");
        task.setTotal(bo.getPointIds().size());
        task.setCompleted(0);

        // 2. 缓存任务状态
        taskCache.put(taskId, task);

        // 3. 异步执行
        executeBatchGenerate(taskId, bo.getPointIds(), bo.getFormat());

        return task;
    }

    /**
     * 异步执行批量生成
     */
    @Async
    public void executeBatchGenerate(String taskId, List<Long> pointIds, String format) {
        try {
            List<BufferedImage> images = new ArrayList<>();
            List<InspectionPoint> points = new ArrayList<>();

            // 1. 批量生成二维码图片
            for (int i = 0; i < pointIds.size(); i++) {
                Long pointId = pointIds.get(i);
                InspectionPoint point = this.getById(pointId);

                if (point != null) {
                    String qrcodeContent = qrcodeUtils.generateQrcodeContent(point);
                    BufferedImage qrcodeImage = qrcodeUtils.generateQrcode(qrcodeContent);

                    images.add(qrcodeImage);
                    points.add(point);

                    // 更新进度
                    QrcodeBatchTaskVo task = taskCache.get(taskId);
                    if (task != null) {
                        task.setCompleted(i + 1);
                    }
                }
            }

            // 2. 生成ZIP或PDF
            String downloadUrl;
            if ("zip".equals(format)) {
                downloadUrl = generateZip(images, pointIds);
            } else {
                downloadUrl = generatePdf(points, images);
            }

            // 3. 标记完成
            QrcodeBatchTaskVo task = taskCache.get(taskId);
            if (task != null) {
                task.setStatus("completed");
                task.setDownloadUrl(downloadUrl);
            }

        } catch (Exception e) {
            log.error("批量生成二维码失败: taskId={}", taskId, e);
            QrcodeBatchTaskVo task = taskCache.get(taskId);
            if (task != null) {
                task.setStatus("failed");
            }
        }
    }

    /**
     * 生成ZIP文件
     */
    private String generateZip(List<BufferedImage> images, List<Long> pointIds) throws IOException {
        String fileName = "qrcode_batch_" + System.currentTimeMillis() + ".zip";
        String filePath = "/tmp/" + fileName;

        File tmpDir = new File("/tmp");
        if (!tmpDir.exists()) {
            tmpDir.mkdirs();
        }

        try (FileOutputStream fos = new FileOutputStream(filePath);
             ZipOutputStream zos = new ZipOutputStream(fos)) {

            for (int i = 0; i < images.size(); i++) {
                BufferedImage image = images.get(i);
                Long pointId = pointIds.get(i);

                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                javax.imageio.ImageIO.write(image, "PNG", baos);
                byte[] imageBytes = baos.toByteArray();

                ZipEntry entry = new ZipEntry("点位二维码_" + pointId + ".png");
                zos.putNextEntry(entry);
                zos.write(imageBytes);
                zos.closeEntry();
            }
        }

        return "/api/files/download/" + fileName;
    }

    /**
     * 生成PDF文件
     */
    private String generatePdf(List<InspectionPoint> points, List<BufferedImage> images) throws IOException {
        String fileName = "qrcode_template_" + System.currentTimeMillis() + ".pdf";
        String filePath = "/tmp/" + fileName;

        File tmpDir = new File("/tmp");
        if (!tmpDir.exists()) {
            tmpDir.mkdirs();
        }

        ByteArrayOutputStream outputStream = pdfTemplateUtils.generatePdfTemplate(points, images);

        try (FileOutputStream fos = new FileOutputStream(filePath)) {
            fos.write(outputStream.toByteArray());
        }

        return "/api/files/download/" + fileName;
    }

    /**
     * 查询批量生成进度
     */
    @Override
    public QrcodeBatchTaskVo getTaskStatus(String taskId) {
        return taskCache.get(taskId);
    }

    /**
     * 搜索巡检点（用于路线配置）
     * <p>执行以下操作：
     * <ul>
     *   <li>根据搜索条件动态构造查询（支持模糊搜索和精确搜索）</li>
     *   <li>分页查询巡检点列表</li>
     *   <li>填充关联信息（部门名称、设备类型标签）</li>
     *   <li>计算卡ID前8位</li>
     *   <li>标记已添加到路线的点位</li>
     * </ul>
     *
     * @param bo 搜索参数
     * @return 搜索结果（分页）
     */
    @Override
    public TableDataInfo<com.ruoyi.inspection.domain.vo.PointSearchVo> searchPoints(com.ruoyi.inspection.domain.bo.PointSearchBo bo) {
        // 1. 构建查询条件
        QueryWrapper queryWrapper = buildSearchQueryWrapper(bo);

        // 2. 创建分页对象（使用Page.of而不是PageQuery.build）
        Page<com.ruoyi.inspection.domain.vo.PointSearchVo> page = Page.of(bo.getPageNum(), bo.getPageSize());

        // 3. 分页查询
        page = this.pageAs(page, queryWrapper, com.ruoyi.inspection.domain.vo.PointSearchVo.class);

        // 4. 填充关联字段
        List<com.ruoyi.inspection.domain.vo.PointSearchVo> records = page.getRecords();
        if (!records.isEmpty()) {
            fillSearchRelatedFields(records, bo.getExcludePointIds());
        }

        return TableDataInfo.build(page);
    }

    /**
     * 构建搜索查询条件
     */
    private QueryWrapper buildSearchQueryWrapper(com.ruoyi.inspection.domain.bo.PointSearchBo bo) {
        QueryWrapper queryWrapper = super.buildBaseQueryWrapper();

        // 只查询未删除的记录
        queryWrapper.eq("del_flag", 0);

        // 所属部门（精确匹配）
        if (ObjectUtil.isNotNull(bo.getDeptId())) {
            queryWrapper.eq("dept_id", bo.getDeptId());
        }

        // 点位编号（模糊搜索）
        if (StrUtil.isNotBlank(bo.getPointCode())) {
            queryWrapper.like("point_code", bo.getPointCode());
        }

        // 点位名称（模糊搜索）
        if (StrUtil.isNotBlank(bo.getPointName())) {
            queryWrapper.like("point_name", bo.getPointName());
        }

        // 卡ID（精确搜索）
        if (StrUtil.isNotBlank(bo.getCardId())) {
            queryWrapper.eq("card_id", bo.getCardId());
        }

        // 卡编号（模糊搜索）
        if (StrUtil.isNotBlank(bo.getCardCode())) {
            queryWrapper.like("card_code", bo.getCardCode());
        }

        // 设备类型（精确匹配）
        if (StrUtil.isNotBlank(bo.getDeviceType())) {
            queryWrapper.eq("device_type", bo.getDeviceType());
        }

        // 排序（按点位编号升序）
        queryWrapper.orderBy("point_code", true);

        return queryWrapper;
    }

    /**
     * 填充搜索结果的关联字段
     */
    private void fillSearchRelatedFields(List<com.ruoyi.inspection.domain.vo.PointSearchVo> records, List<Long> excludePointIds) {
        // 设备类型映射（TODO: 从数据字典动态获取）
        Map<String, String> deviceTypeMap = new HashMap<>();
        deviceTypeMap.put("transformer", "变压器");
        deviceTypeMap.put("distribution_cabinet", "配电柜");
        deviceTypeMap.put("water_pump", "水泵");
        deviceTypeMap.put("switchgear", "开关柜");
        deviceTypeMap.put("fire_equipment", "消防设备");
        deviceTypeMap.put("air_conditioner", "空调设备");
        deviceTypeMap.put("lighting", "照明设备");
        deviceTypeMap.put("other", "其他");

        // 已添加点位ID集合
        Set<Long> excludeSet = excludePointIds != null ? new HashSet<>(excludePointIds) : Collections.emptySet();

        for (com.ruoyi.inspection.domain.vo.PointSearchVo vo : records) {
            // 填充部门名称（使用InspectionRouteMapper的方法）
            if (vo.getDeptId() != null) {
                // TODO: 需要通过某种方式获取部门名称，暂时使用SQL查询
                String deptName = inspectionPointMapper.selectDeptNameById(vo.getDeptId());
                vo.setDeptName(deptName);
            }

            // 填充设备类型标签
            if (StrUtil.isNotBlank(vo.getDeviceType())) {
                vo.setDeviceTypeLabel(deviceTypeMap.getOrDefault(vo.getDeviceType(), vo.getDeviceType()));
            }

            // 设置卡ID前8位
            if (StrUtil.isNotBlank(vo.getCardId()) && vo.getCardId().length() >= 8) {
                vo.setCardIdShort(vo.getCardId().substring(0, 8));
            } else {
                vo.setCardIdShort(vo.getCardId());
            }

            // 标记是否已添加到路线
            vo.setIsAdded(excludeSet.contains(vo.getPointId()));
        }
    }

}

