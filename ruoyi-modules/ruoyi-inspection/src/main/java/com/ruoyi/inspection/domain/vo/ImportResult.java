package com.ruoyi.inspection.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 导入结果返回对象
 *
 * @author James (Developer Agent)
 * @date 2025-11-11
 */
@Data
public class ImportResult implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 成功导入的记录数
     */
    private Integer successCount = 0;

    /**
     * 失败的记录数
     */
    private Integer failureCount = 0;

    /**
     * 错误信息列表
     */
    private List<ImportError> errors = new ArrayList<>();

    /**
     * 添加错误信息
     *
     * @param row 行号
     * @param field 字段名
     * @param message 错误信息
     */
    public void addError(Integer row, String field, String message) {
        ImportError error = new ImportError();
        error.setRow(row);
        error.setField(field);
        error.setMessage(message);
        this.errors.add(error);
        this.failureCount++;
    }

    /**
     * 是否有错误
     */
    public boolean hasErrors() {
        return !errors.isEmpty();
    }

    /**
     * 获取错误摘要信息
     */
    public String getErrorSummary() {
        if (!hasErrors()) {
            return String.format("成功导入 %d 条记录", successCount);
        }
        return String.format("成功导入 %d 条记录，失败 %d 条记录", successCount, failureCount);
    }

    /**
     * 导入错误信息
     */
    @Data
    public static class ImportError implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        /**
         * 行号（Excel中的行号）
         */
        private Integer row;

        /**
         * 字段名
         */
        private String field;

        /**
         * 错误信息
         */
        private String message;

        /**
         * 原始数据（用于失败记录导出）
         */
        private Object originalData;
    }
}
