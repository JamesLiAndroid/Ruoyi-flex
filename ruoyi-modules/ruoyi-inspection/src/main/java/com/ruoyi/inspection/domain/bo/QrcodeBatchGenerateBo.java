package com.ruoyi.inspection.domain.bo;

import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.util.List;

/**
 * 二维码批量生成业务对象
 *
 * @author James (Developer Agent)
 * @date 2025-11-17
 */
@Data
@AutoMapper(target = com.ruoyi.inspection.domain.vo.QrcodeBatchTaskVo.class)
public class QrcodeBatchGenerateBo {

    /**
     * 点位ID列表
     */
    @NotEmpty(message = "点位ID列表不能为空", groups = {AddGroup.class, EditGroup.class})
    private List<Long> pointIds;

    /**
     * 导出格式：zip(图片打包) 或 pdf(打印模板)
     */
    @NotEmpty(message = "导出格式不能为空", groups = {AddGroup.class, EditGroup.class})
    @Pattern(regexp = "zip|pdf", message = "导出格式必须为zip或pdf", groups = {AddGroup.class, EditGroup.class})
    private String format;
}
