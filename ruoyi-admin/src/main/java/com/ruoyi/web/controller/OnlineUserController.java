package com.ruoyi.web.controller;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.ruoyi.common.core.core.domain.R;
import com.ruoyi.common.core.core.domain.model.LoginUser;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.orm.core.page.PageQuery;
import com.ruoyi.common.orm.core.page.TableDataInfo;
import com.ruoyi.system.service.ISysUserService;
import com.ruoyi.system.domain.vo.SysUserVo;
import com.ruoyi.web.domain.vo.OnlineUserVo;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 在线用户管理
 *
 * @author Claude (AI Assistant)
 */
@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/auth")
public class OnlineUserController {

    @Resource
    private ISysUserService userService;

    /**
     * 在线用户列表
     * GET /auth/online
     *
     * @param userName 用户名（可选，用于搜索）
     * @param pageQuery 分页参数
     * @return 在线用户列表
     */
    @GetMapping("/online")
    public TableDataInfo<OnlineUserVo> list(
            @RequestParam(required = false) String userName,
            PageQuery pageQuery) {

        try {
            // 获取所有在线用户的token
            List<String> tokenList = StpUtil.searchTokenValue("", 0, -1, false);

            // 转换为在线用户VO
            List<OnlineUserVo> list = new ArrayList<>();
            for (String token : tokenList) {
                try {
                    // 根据token获取登录ID
                    Object loginId = StpUtil.getLoginIdByToken(token);
                    if (ObjectUtil.isNull(loginId)) {
                        continue;
                    }

                    // 获取登录用户信息
                    LoginUser loginUser = (LoginUser) StpUtil.getTokenSessionByToken(token).get(com.ruoyi.common.security.utils.LoginHelper.LOGIN_USER_KEY);
                    if (ObjectUtil.isNull(loginUser)) {
                        continue;
                    }

                    // 如果指定了用户名搜索条件，进行过滤
                    if (StringUtils.isNotBlank(userName) && !loginUser.getUsername().contains(userName)) {
                        continue;
                    }

                    // 构建在线用户VO
                    OnlineUserVo vo = new OnlineUserVo();
                    vo.setTokenId(token);
                    vo.setUserId(loginUser.getUserId());
                    vo.setUserName(loginUser.getUsername());
                    vo.setNickName(loginUser.getNickname());
                    vo.setDeptName(loginUser.getDeptName());
                    vo.setClientKey(loginUser.getClientKey());
                    vo.setDeviceType(loginUser.getDeviceType());

                    // 获取登录时间（使用token超时时间推算）
                    long tokenTimeout = StpUtil.getTokenTimeout(token);
                    if (tokenTimeout > 0) {
                        long tokenMaxTimeout = StpUtil.getTokenSessionByToken(token).getTimeout();
                        long loginTime = System.currentTimeMillis() - (tokenMaxTimeout - tokenTimeout) * 1000;
                        vo.setLoginTime(new Date(loginTime));
                    }

                    // 从用户信息中获取登录IP
                    SysUserVo user = userService.selectUserById(loginUser.getUserId());
                    if (ObjectUtil.isNotNull(user)) {
                        vo.setLoginIp(user.getLoginIp());
                    }

                    list.add(vo);

                } catch (Exception e) {
                    log.warn("获取token信息失败: {}", token, e);
                }
            }

            // 手动分页
            int pageNum = pageQuery.getPageNum();
            int pageSize = pageQuery.getPageSize();
            int total = list.size();
            int start = (pageNum - 1) * pageSize;
            int end = Math.min(start + pageSize, total);

            List<OnlineUserVo> pageList;
            if (start < total) {
                pageList = list.subList(start, end);
            } else {
                pageList = new ArrayList<>();
            }

            TableDataInfo<OnlineUserVo> dataTable = new TableDataInfo<>();
            dataTable.setCode(200);
            dataTable.setMsg("查询成功");
            dataTable.setRows(pageList);
            dataTable.setTotal((long) total);

            return dataTable;

        } catch (Exception e) {
            log.error("查询在线用户列表失败", e);
            TableDataInfo<OnlineUserVo> dataTable = new TableDataInfo<>();
            dataTable.setCode(500);
            dataTable.setMsg("查询失败：" + e.getMessage());
            dataTable.setRows(new ArrayList<>());
            dataTable.setTotal(0L);
            return dataTable;
        }
    }

    /**
     * 强制用户下线
     * DELETE /auth/online/{tokenId}
     *
     * @param tokenId token ID
     * @return 操作结果
     */
    @DeleteMapping("/online/{tokenId}")
    public R<Void> forceLogout(@PathVariable String tokenId) {
        try {
            // 获取被踢出用户的信息（用于日志记录）
            String targetUsername = "未知用户";
            try {
                Object loginId = StpUtil.getLoginIdByToken(tokenId);
                if (ObjectUtil.isNotNull(loginId)) {
                    LoginUser loginUser = (LoginUser) StpUtil.getTokenSessionByToken(tokenId)
                            .get(com.ruoyi.common.security.utils.LoginHelper.LOGIN_USER_KEY);
                    if (ObjectUtil.isNotNull(loginUser)) {
                        targetUsername = loginUser.getUsername();
                    }
                }
            } catch (Exception e) {
                log.warn("获取被踢出用户信息失败", e);
            }

            // 踢出指定token
            StpUtil.kickoutByTokenValue(tokenId);

            // 记录操作日志
            String operatorUsername = com.ruoyi.common.security.utils.LoginHelper.getUsername();
            log.info("管理员 {} 强制用户 {} 下线，tokenId: {}", operatorUsername, targetUsername, tokenId);

            return R.ok("强制下线成功");

        } catch (Exception e) {
            log.error("强制下线失败，tokenId: {}", tokenId, e);
            return R.fail("强制下线失败：" + e.getMessage());
        }
    }

}
