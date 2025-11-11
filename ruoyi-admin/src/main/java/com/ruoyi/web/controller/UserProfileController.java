package com.ruoyi.web.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.secure.BCrypt;
import cn.dev33.satoken.stp.SaLoginModel;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.ObjectUtil;
import com.ruoyi.common.core.core.domain.R;
import com.ruoyi.common.core.core.domain.model.ChangePasswordBody;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.utils.ValidatorUtils;
import com.ruoyi.common.security.utils.LoginHelper;
import com.ruoyi.system.domain.bo.SysUserBo;
import com.ruoyi.system.domain.vo.SysUserVo;
import com.ruoyi.system.service.ISysUserService;
import com.ruoyi.web.domain.vo.LoginVo;
import com.ruoyi.web.service.SysLoginService;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户个人信息管理
 *
 * @author Claude (AI Assistant)
 */
@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/auth")
public class UserProfileController {

    @Resource
    private ISysUserService userService;

    @Resource
    private SysLoginService loginService;

    /**
     * 首次登录修改密码
     * POST /auth/changePassword
     *
     * @param body 修改密码请求体
     * @return 登录响应（包含新token）
     */
    @PostMapping("/changePassword")
    @SaCheckLogin
    public R<LoginVo> changePassword(@Validated @RequestBody ChangePasswordBody body) {
        // 1. 验证两次密码输入是否一致
        if (!body.getNewPassword().equals(body.getConfirmPassword())) {
            return R.fail("两次输入的密码不一致");
        }

        // 2. 获取当前登录用户
        Long userId = LoginHelper.getUserId();
        SysUserVo user = userService.selectUserById(userId);
        if (ObjectUtil.isNull(user)) {
            return R.fail("用户不存在");
        }

        // 3. 验证旧密码
        if (!BCrypt.checkpw(body.getOldPassword(), user.getPassword())) {
            return R.fail("原密码错误");
        }

        // 4. 验证新密码是否与旧密码相同
        if (body.getOldPassword().equals(body.getNewPassword())) {
            return R.fail("新密码不能与旧密码相同");
        }

        // 5. 更新密码（首次登录标记功能暂时禁用）
        SysUserBo updateUser = new SysUserBo();
        updateUser.setUserId(userId);
        updateUser.setPassword(BCrypt.hashpw(body.getNewPassword()));
        // TODO: 首次登录功能需要在SysUser表中添加is_first_login字段
        // updateUser.setIsFirstLogin("0");
        boolean updateResult = userService.updateUserProfile(updateUser);

        if (!updateResult) {
            return R.fail("密码修改失败");
        }

        // 6. 保存当前设备类型（在logout前获取）
        String currentDeviceType = LoginHelper.getLoginUser().getDeviceType();

        // 7. 踢出当前临时token
        StpUtil.logout();

        // 8. 重新登录，生成正式token
        try {
            // 重新查询用户信息（已更新密码）
            SysUserVo updatedUser = userService.selectUserById(userId);
            com.ruoyi.common.core.core.domain.model.LoginUser loginUser = loginService.buildLoginUser(updatedUser);

            // 使用正常的token配置
            SaLoginModel model = new SaLoginModel();
            model.setDevice(currentDeviceType);
            // 使用默认的超时时间配置
            LoginHelper.login(loginUser, model);

            // 9. 返回新的token
            LoginVo loginVo = new LoginVo();
            loginVo.setAccessToken(StpUtil.getTokenValue());
            loginVo.setExpireIn(StpUtil.getTokenTimeout());
            loginVo.setRequirePasswordChange(false);
            loginVo.setMessage("密码修改成功");

            log.info("用户 {} 首次登录修改密码成功", user.getUserName());
            return R.ok(loginVo);

        } catch (Exception e) {
            log.error("重新登录失败", e);
            return R.fail("密码修改成功，但重新登录失败，请手动登录");
        }
    }

}
