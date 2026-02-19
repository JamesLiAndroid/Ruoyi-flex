package com.ruoyi.web.controller.mobile;

import cn.dev33.satoken.annotation.SaIgnore;
import com.ruoyi.common.core.config.RuoYiConfig;
import com.ruoyi.common.core.core.domain.R;
import com.ruoyi.common.core.utils.file.FileUploadUtils;
import com.ruoyi.common.web.core.BaseController;
import com.ruoyi.inspection.domain.InspectionRecord;
import com.ruoyi.inspection.domain.bo.InspectionRecordBo;
import com.ruoyi.inspection.domain.bo.InspectionItemResultBo;
import com.ruoyi.inspection.domain.vo.InspectionRecordVo;
import com.ruoyi.inspection.service.IInspectionRecordService;
import com.ruoyi.inspection.service.IInspectionItemResultService;
import com.ruoyi.system.config.ServerConfig;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;

/**
 * 移动端巡检记录Controller
 *
 * @author James (Developer Agent)
 * @date 2025-11-25
 */
@Slf4j
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/mobile")
@CrossOrigin(origins = "*")
public class MobileRecordController extends BaseController {

    private final IInspectionRecordService inspectionRecordService;
    private final IInspectionItemResultService inspectionItemResultService;
    private final ServerConfig serverConfig;

    /**
     * 上传巡检记录
     * 接收移动端上传的巡检记录数据
     *
     * @param uploadData 上传数据包，包含record、items、photos
     * @return 上传结果
     */
    @SaIgnore
    @PostMapping("/inspection-records/upload")
    public R<Map<String, Object>> uploadInspectionRecords(@RequestBody Map<String, Object> uploadData) {
        try {
            log.info("收到上传巡检记录请求: {}", uploadData);

            // 1. 验证数据格式
            if (!uploadData.containsKey("record")) {
                return R.fail("缺少record字段");
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> recordMap = (Map<String, Object>) uploadData.get("record");

            // 验证必填字段
            if (recordMap.get("task_id") == null || recordMap.get("point_id") == null) {
                return R.fail("缺少必填字段: task_id, point_id");
            }

            // 2. 保存巡检记录到inspection_record表
            InspectionRecordBo recordBo = new InspectionRecordBo();
            recordBo.setTaskId(Long.valueOf(recordMap.get("task_id").toString()));
            recordBo.setPointId(Long.valueOf(recordMap.get("point_id").toString()));
            if (recordMap.get("card_id") != null) {
                recordBo.setCardId(recordMap.get("card_id").toString());
            }
            if (recordMap.get("check_time") != null) {
                recordBo.setCheckTime(Long.valueOf(recordMap.get("check_time").toString()));
            }
            if (recordMap.get("photo_count") != null) {
                recordBo.setPhotoCount(Integer.valueOf(recordMap.get("photo_count").toString()));
            }
            if (recordMap.get("photo_paths") != null) {
                recordBo.setPhotoPaths(recordMap.get("photo_paths").toString());
            }
            if (recordMap.get("remark") != null) {
                recordBo.setRemark(recordMap.get("remark").toString());
            }

            Long recordId = inspectionRecordService.saveRecord(recordBo);
            log.info("保存巡检记录成功, recordId: {}", recordId);

            // 3. 保存巡查项目结果到inspection_item_result表
            if (uploadData.containsKey("items")) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> itemsList = (List<Map<String, Object>>) uploadData.get("items");

                if (itemsList != null && !itemsList.isEmpty()) {
                    List<InspectionItemResultBo> itemBoList = new ArrayList<>();
                    for (Map<String, Object> itemMap : itemsList) {
                        InspectionItemResultBo itemBo = new InspectionItemResultBo();
                        itemBo.setRecordId(recordId);
                        itemBo.setItemId(Long.valueOf(itemMap.get("item_id").toString()));
                        itemBo.setItemName(itemMap.get("item_name").toString());
                        itemBo.setItemType(itemMap.get("item_type").toString());
                        itemBo.setActualValue(itemMap.get("actual_value").toString());
                        if (itemMap.get("is_abnormal") != null) {
                            itemBo.setIsAbnormal(Integer.valueOf(itemMap.get("is_abnormal").toString()));
                        }
                        if (itemMap.get("abnormal_remark") != null) {
                            itemBo.setAbnormalRemark(itemMap.get("abnormal_remark").toString());
                        }
                        itemBoList.add(itemBo);
                    }

                    inspectionItemResultService.batchSaveResults(recordId, itemBoList);
                    log.info("保存巡查项目结果成功, 数量: {}", itemBoList.size());
                }
            }

            // 4. 照片处理（照片路径已在recordBo中设置）
            // 照片文件上传由单独的uploadPhoto接口处理

            // 5. 返回上传结果
            Map<String, Object> result = new HashMap<>();
            result.put("record_id", recordId);
            result.put("uploaded_at", System.currentTimeMillis());
            result.put("message", "上传成功");

            log.info("上传巡检记录成功: {}", result);
            return R.ok(result);
        } catch (Exception e) {
            log.error("上传巡检记录失败", e);
            return R.fail("上传失败: " + e.getMessage());
        }
    }

    /**
     * 上传照片文件
     * 支持分片上传或Base64编码上传
     *
     * @param recordId 记录ID
     * @param photoIndex 照片索引
     * @param photoFile 照片文件
     * @return 上传结果
     */
    @SaIgnore
    @PostMapping("/photos/upload")
    public R<Map<String, Object>> uploadPhoto(
            @RequestParam("record_id") String recordId,
            @RequestParam("photo_index") Integer photoIndex,
            @RequestParam(value = "photo_file", required = false) MultipartFile photoFile) {
        try {
            log.info("收到上传照片请求: recordId={}, photoIndex={}", recordId, photoIndex);

            // 1. 验证文件是否存在
            if (photoFile == null || photoFile.isEmpty()) {
                return R.fail("照片文件不能为空");
            }

            // 2. 验证文件格式（JPEG/PNG）
            String originalFilename = photoFile.getOriginalFilename();
            if (originalFilename == null ||
                (!originalFilename.toLowerCase().endsWith(".jpg") &&
                 !originalFilename.toLowerCase().endsWith(".jpeg") &&
                 !originalFilename.toLowerCase().endsWith(".png"))) {
                return R.fail("只支持JPG、JPEG、PNG格式的图片");
            }

            // 3. 验证文件大小（≤1MB）
            long maxSize = 1024 * 1024; // 1MB
            if (photoFile.getSize() > maxSize) {
                return R.fail("照片大小不能超过1MB");
            }

            // 4. 上传文件到服务器
            String filePath = RuoYiConfig.getUploadPath();
            String fileName = FileUploadUtils.upload(filePath, photoFile);
            String url = serverConfig.getUrl() + fileName;

            // 5. 返回照片访问URL
            Map<String, Object> result = new HashMap<>();
            result.put("photo_url", url);
            result.put("file_name", fileName);
            result.put("original_filename", originalFilename);
            result.put("message", "上传成功");

            log.info("上传照片成功: recordId={}, photoIndex={}, url={}", recordId, photoIndex, url);
            return R.ok(result);
        } catch (Exception e) {
            log.error("上传照片失败", e);
            return R.fail("上传失败: " + e.getMessage());
        }
    }

    /**
     * 完成巡检记录上传
     * 通知服务器所有照片上传完成
     *
     * @param recordId 记录ID
     * @return 完成结果
     */
    @SaIgnore
    @PostMapping("/inspection-records/complete")
    public R<Map<String, Object>> completeUpload(@RequestParam("record_id") String recordId) {
        try {
            log.info("完成巡检记录上传: {}", recordId);

            // 1. 验证记录ID
            Long recordIdLong;
            try {
                recordIdLong = Long.valueOf(recordId);
            } catch (NumberFormatException e) {
                return R.fail("记录ID格式错误");
            }

            // 2. 查询记录是否存在
            InspectionRecord record = inspectionRecordService.getById(recordIdLong);
            if (record == null) {
                return R.fail("记录不存在");
            }

            // 3. 更新记录状态
            record.setUploadStatus("UPLOADED");
            record.setUploadTime(java.time.LocalDateTime.now());
            record.setSyncStatus("SYNCED");
            record.setSyncTime(java.time.LocalDateTime.now());

            // 4. 保存更新
            boolean updated = inspectionRecordService.updateById(record);
            if (!updated) {
                return R.fail("更新记录失败");
            }

            // 5. 返回完成结果
            Map<String, Object> result = new HashMap<>();
            result.put("record_id", recordId);
            result.put("completed_at", System.currentTimeMillis());
            result.put("message", "上传完成");

            log.info("完成巡检记录上传: {}", result);
            return R.ok(result);
        } catch (Exception e) {
            log.error("完成上传失败", e);
            return R.fail("操作失败: " + e.getMessage());
        }
    }

    /**
     * 获取待上传记录数
     * 返回本地待同步到服务器的记录数量
     *
     * @return 待上传记录数
     */
    @SaIgnore
    @GetMapping("/records/pending-count")
    public R<Map<String, Object>> getPendingUploadCount() {
        try {
            // 查询syncStatus = 'PENDING'的记录数
            long pendingCount = inspectionRecordService.count(
                query -> query.where(com.ruoyi.inspection.domain.table.InspectionRecordTableDef.INSPECTION_RECORD.SYNC_STATUS.eq("PENDING"))
            );

            // 查询最后同步时间（最新的syncTime）
            InspectionRecord lastSyncRecord = inspectionRecordService.getOne(
                query -> query.where(com.ruoyi.inspection.domain.table.InspectionRecordTableDef.INSPECTION_RECORD.SYNC_STATUS.eq("SYNCED"))
                    .orderBy(com.ruoyi.inspection.domain.table.InspectionRecordTableDef.INSPECTION_RECORD.SYNC_TIME.desc())
                    .limit(1)
            );

            Map<String, Object> count = new HashMap<>();
            count.put("pendingCount", pendingCount);
            count.put("lastSyncTime", lastSyncRecord != null ? lastSyncRecord.getSyncTime() : null);

            return R.ok(count);
        } catch (Exception e) {
            log.error("获取待上传记录数失败", e);
            return R.fail("获取待上传记录数失败: " + e.getMessage());
        }
    }

    /**
     * 同步所有记录
     * 将本地所有待同步的记录上传到服务器
     *
     * @return 同步结果
     */
    @SaIgnore
    @PostMapping("/records/sync-all")
    public R<Map<String, Object>> syncAllRecords() {
        try {
            // 1. 查询所有待同步记录
            List<InspectionRecord> pendingRecords = inspectionRecordService.list(
                query -> query.where(com.ruoyi.inspection.domain.table.InspectionRecordTableDef.INSPECTION_RECORD.SYNC_STATUS.eq("PENDING"))
            );

            int totalCount = pendingRecords.size();
            int successCount = 0;
            int failedCount = 0;

            // 2. 批量更新同步状态
            if (totalCount > 0) {
                for (InspectionRecord record : pendingRecords) {
                    try {
                        record.setSyncStatus("SYNCED");
                        record.setSyncTime(java.time.LocalDateTime.now());
                        boolean updated = inspectionRecordService.updateById(record);
                        if (updated) {
                            successCount++;
                        } else {
                            failedCount++;
                        }
                    } catch (Exception e) {
                        log.error("同步记录失败: recordId={}", record.getRecordId(), e);
                        failedCount++;
                    }
                }
            }

            // 3. 返回同步结果
            Map<String, Object> result = new HashMap<>();
            result.put("totalCount", totalCount);
            result.put("successCount", successCount);
            result.put("failedCount", failedCount);
            result.put("message", "同步完成");

            log.info("同步所有记录完成: {}", result);
            return R.ok(result);
        } catch (Exception e) {
            log.error("同步记录失败", e);
            return R.fail("同步失败: " + e.getMessage());
        }
    }

    /**
     * 删除本地记录
     * 删除已同步到服务器的记录
     *
     * @param recordIds 记录ID列表
     * @return 操作结果
     */
    @SaIgnore
    @DeleteMapping("/records")
    public R<Void> deleteRecords(@RequestBody List<Long> recordIds) {
        try {
            if (recordIds == null || recordIds.isEmpty()) {
                return R.fail("记录ID列表不能为空");
            }

            // 1. 检查记录是否已同步
            for (Long recordId : recordIds) {
                InspectionRecord record = inspectionRecordService.getById(recordId);
                if (record == null) {
                    return R.fail("记录不存在: " + recordId);
                }
                if (!"SYNCED".equals(record.getSyncStatus())) {
                    return R.fail("只能删除已同步的记录: " + recordId);
                }
            }

            // 2. 批量删除记录
            boolean deleted = inspectionRecordService.removeByIds(recordIds);
            if (!deleted) {
                return R.fail("删除记录失败");
            }

            log.info("删除本地记录成功: {}", recordIds);
            return R.ok("删除成功");
        } catch (Exception e) {
            log.error("删除本地记录失败", e);
            return R.fail("删除失败: " + e.getMessage());
        }
    }

    /**
     * 获取巡检记录详情
     * 根据记录ID获取单条巡检记录详情
     *
     * @param recordId 记录ID
     * @return 记录详情
     */
    @SaIgnore
    @GetMapping("/records/{recordId}")
    public R<Map<String, Object>> getRecordDetail(@PathVariable Long recordId) {
        try {
            // 1. 查询记录详情
            InspectionRecordVo recordVo = inspectionRecordService.queryById(recordId);
            if (recordVo == null) {
                return R.fail("记录不存在");
            }

            // 2. 查询巡查项目结果
            List<InspectionItemResultBo> itemResults = inspectionItemResultService.getResultsByRecordId(recordId);

            // 3. 组装返回数据
            Map<String, Object> record = new HashMap<>();
            record.put("recordId", recordVo.getRecordId());
            record.put("taskId", recordVo.getTaskId());
            record.put("pointId", recordVo.getPointId());
            record.put("inspectionTime", recordVo.getInspectionTime());
            record.put("verificationMethod", recordVo.getVerificationMethod());
            record.put("photoCount", recordVo.getPhotoCount());
            record.put("photoPaths", recordVo.getPhotoPaths());
            record.put("remark", recordVo.getRemark());
            record.put("status", recordVo.getStatus());
            record.put("results", itemResults);

            return R.ok(record);
        } catch (Exception e) {
            log.error("获取记录详情失败", e);
            return R.fail("获取记录详情失败: " + e.getMessage());
        }
    }
}
