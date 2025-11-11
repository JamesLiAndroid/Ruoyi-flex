package com.ruoyi.common.core.core.domain.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * 修改密码请求对象
 *
 * @author Claude (AI Assistant)
 */
@Data
public class ChangePasswordBody {

    /**
     * 旧密码
     */
    @NotBlank(message = "旧密码不能为空")
    private String oldPassword;

    /**
     * 新密码
     * 密码规则：必须包含大小写字母和数字，长度8-20位
     */
    @NotBlank(message = "新密码不能为空")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)[^]{8,20}$",
             message = "密码必须包含大小写字母和数字，长度8-20位")
    private String newPassword;

    /**
     * 确认密码
     */
    @NotBlank(message = "确认密码不能为空")
    private String confirmPassword;

}
