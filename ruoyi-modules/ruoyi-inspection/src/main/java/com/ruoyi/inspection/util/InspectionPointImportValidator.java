package com.ruoyi.inspection.util;

import com.mybatisflex.core.query.QueryWrapper;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.inspection.domain.InspectionPoint;
import com.ruoyi.inspection.domain.excel.InspectionPointExcelDto;
import com.ruoyi.inspection.mapper.InspectionPointMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

import static com.ruoyi.inspection.domain.table.InspectionPointTableDef.INSPECTION_POINT;

/**
 * 巡检点位导入校验工具类
 *
 * @author James (Developer Agent)
 * @date 2025-11-11
 */
@Slf4j
@Component
public class InspectionPointImportValidator {

    @Resource
    private InspectionPointMapper inspectionPointMapper;

    /**
     * 校验必填字段
     *
     * @param dto Excel数据行
     * @param row 行号
     */
    public void validateRequired(InspectionPointExcelDto dto, Integer row) {
        if (dto.getPointCode() == null || dto.getPointCode().trim().isEmpty()) {
            throw new ValidationException(row, "巡检点编号", "巡检点编号不能为空");
        }
        if (dto.getPointName() == null || dto.getPointName().trim().isEmpty()) {
            throw new ValidationException(row, "巡检点名称", "巡检点名称不能为空");
        }
        if (dto.getCardId() == null || dto.getCardId().trim().isEmpty()) {
            throw new ValidationException(row, "卡ID", "卡ID不能为空");
        }
        if (dto.getDeptName() == null || dto.getDeptName().trim().isEmpty()) {
            throw new ValidationException(row, "所属部门", "所属部门不能为空");
        }
    }

    /**
     * 校验卡ID格式
     *
     * @param cardId 卡ID
     * @param row 行号
     */
    public void validateCardId(String cardId, Integer row) {
        if (cardId == null || !cardId.matches("^[A-F0-9]{8,16}$")) {
            throw new ValidationException(row, "卡ID", "卡ID格式错误，必须为8-16位十六进制字符（A-F和0-9）");
        }
    }

    /**
     * 校验经纬度
     * <p>规则：
     * <ul>
     *   <li>经度和纬度必须同时填写或同时为空</li>
     *   <li>经度范围：-180.0 ~ 180.0</li>
     *   <li>纬度范围：-90.0 ~ 90.0</li>
     * </ul>
     *
     * @param longitude 经度
     * @param latitude 纬度
     * @param row 行号
     */
    public void validateCoordinates(BigDecimal longitude, BigDecimal latitude, Integer row) {
        boolean hasLongitude = longitude != null;
        boolean hasLatitude = latitude != null;

        // 经纬度必须成对出现
        if (hasLongitude != hasLatitude) {
            throw new ValidationException(row, "经纬度", "经度和纬度必须同时填写或同时为空");
        }

        // 校验经度范围
        if (hasLongitude) {
            if (longitude.compareTo(new BigDecimal("-180.0")) < 0 || longitude.compareTo(new BigDecimal("180.0")) > 0) {
                throw new ValidationException(row, "经度", "经度范围：-180.0 ~ 180.0");
            }
        }

        // 校验纬度范围
        if (hasLatitude) {
            if (latitude.compareTo(new BigDecimal("-90.0")) < 0 || latitude.compareTo(new BigDecimal("90.0")) > 0) {
                throw new ValidationException(row, "纬度", "纬度范围：-90.0 ~ 90.0");
            }
        }
    }

    /**
     * 解析部门名称路径，返回部门ID
     * <p>示例：生产部/车间A → 查询部门树获取最终部门ID
     *
     * @param deptPath 部门路径（如：生产部/车间A）
     * @param tenantId 租户ID
     * @param row 行号
     * @return 部门ID
     */
    public Long parseDeptName(String deptPath, Long tenantId, Integer row) {
        if (deptPath == null || deptPath.trim().isEmpty()) {
            throw new ValidationException(row, "所属部门", "所属部门不能为空");
        }

        String[] parts = deptPath.split("/");
        Long parentId = 0L;

        for (String deptName : parts) {
            deptName = deptName.trim();
            if (deptName.isEmpty()) {
                throw new ValidationException(row, "所属部门", "部门路径格式错误：" + deptPath);
            }

            // 直接查询sys_dept表（不引入ruoyi-system模块）
            Long deptId = findDeptIdByNameAndParent(deptName, parentId, tenantId);
            if (deptId == null) {
                throw new ValidationException(row, "所属部门",
                    String.format("部门不存在：%s（完整路径：%s）", deptName, deptPath));
            }
            parentId = deptId;
        }

        return parentId;
    }

    /**
     * 根据部门名称和父部门ID查询部门ID
     *
     * @param deptName 部门名称
     * @param parentId 父部门ID
     * @param tenantId 租户ID
     * @return 部门ID，不存在返回null
     */
    private Long findDeptIdByNameAndParent(String deptName, Long parentId, Long tenantId) {
        // 使用原生SQL查询sys_dept表
        String sql = "SELECT dept_id FROM sys_dept WHERE dept_name = ? AND parent_id = ? AND tenant_id = ? AND del_flag = 0";
        try {
            return inspectionPointMapper.selectOneByQueryAs(
                QueryWrapper.create().from("sys_dept")
                    .where("dept_name = ? AND parent_id = ? AND tenant_id = ? AND del_flag = 0",
                        deptName, parentId, tenantId),
                Long.class
            );
        } catch (Exception e) {
            log.error("查询部门失败：deptName={}, parentId={}, tenantId={}", deptName, parentId, tenantId, e);
            return null;
        }
    }

    /**
     * 校验巡检点编号唯一性
     * <p>同一租户、同一部门内唯一
     *
     * @param pointCode 巡检点编号
     * @param deptId 部门ID
     * @param tenantId 租户ID
     * @param row 行号
     */
    public void checkPointCodeUnique(String pointCode, Long deptId, Long tenantId, Integer row) {
        QueryWrapper qw = QueryWrapper.create()
            .select(INSPECTION_POINT.POINT_ID)
            .from(INSPECTION_POINT)
            .where(INSPECTION_POINT.POINT_CODE.eq(pointCode))
            .and(INSPECTION_POINT.DEPT_ID.eq(deptId))
            .and(INSPECTION_POINT.TENANT_ID.eq(tenantId))
            .and(INSPECTION_POINT.DEL_FLAG.eq(0));

        Long existingId = inspectionPointMapper.selectOneByQueryAs(qw, Long.class);
        if (existingId != null) {
            throw new ValidationException(row, "巡检点编号",
                String.format("巡检点编号 '%s' 在当前部门下已存在", pointCode));
        }
    }

    /**
     * 校验卡ID唯一性
     * <p>同一租户内唯一
     *
     * @param cardId 卡ID
     * @param tenantId 租户ID
     * @param row 行号
     */
    public void checkCardIdUnique(String cardId, Long tenantId, Integer row) {
        QueryWrapper qw = QueryWrapper.create()
            .select(INSPECTION_POINT.POINT_ID)
            .from(INSPECTION_POINT)
            .where(INSPECTION_POINT.CARD_ID.eq(cardId))
            .and(INSPECTION_POINT.TENANT_ID.eq(tenantId))
            .and(INSPECTION_POINT.DEL_FLAG.eq(0));

        Long existingId = inspectionPointMapper.selectOneByQueryAs(qw, Long.class);
        if (existingId != null) {
            throw new ValidationException(row, "卡ID",
                String.format("卡ID '%s' 已被其他巡检点使用", cardId));
        }
    }

    /**
     * 校验异常
     */
    public static class ValidationException extends RuntimeException {
        private final Integer row;
        private final String field;
        private final String message;

        public ValidationException(Integer row, String field, String message) {
            super(String.format("第%d行，字段[%s]：%s", row, field, message));
            this.row = row;
            this.field = field;
            this.message = message;
        }

        public Integer getRow() {
            return row;
        }

        public String getField() {
            return field;
        }

        @Override
        public String getMessage() {
            return message;
        }
    }
}
