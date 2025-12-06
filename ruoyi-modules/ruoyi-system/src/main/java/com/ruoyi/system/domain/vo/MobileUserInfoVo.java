package com.ruoyi.system.domain.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 移动端用户信息 VO
 * 用于移动端登录后返回的用户信息
 *
 * @author James (Developer Agent)
 * @date 2025-12-02
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MobileUserInfoVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    @JsonProperty("user_id")
    private Long userId;

    /**
     * 用户账号
     */
    private String username;

    /**
     * 用户真实姓名
     */
    @JsonProperty("real_name")
    private String realName;

    /**
     * 部门ID
     */
    @JsonProperty("dept_id")
    private Long deptId;

    /**
     * 部门名称
     */
    @JsonProperty("dept_name")
    private String deptName;

    /**
     * 角色列表
     */
    private String[] roles;

    /**
     * 手机号码
     */
    private String phonenumber;

    /**
     * 邮箱
     */
    private String email;
}
