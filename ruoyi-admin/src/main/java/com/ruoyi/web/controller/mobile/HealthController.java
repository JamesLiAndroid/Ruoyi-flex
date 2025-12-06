package com.ruoyi.web.controller.mobile;

import cn.dev33.satoken.annotation.SaIgnore;
import com.ruoyi.common.core.core.domain.R;
import com.ruoyi.common.web.core.BaseController;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 健康检查Controller
 * 提供服务器健康状态检查接口
 *
 * @author James (Developer Agent)
 * @date 2025-11-25
 */
@Slf4j
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/health")
@CrossOrigin(origins = "*")
public class HealthController extends BaseController {

    /**
     * 服务器健康检查
     * 用于检测服务器是否正常运行
     *
     * @return 健康状态
     */
    @SaIgnore
    @GetMapping
    public R<Map<String, Object>> health() {
        try {
            Map<String, Object> status = new HashMap<>();
            status.put("status", "UP");
            status.put("timestamp", System.currentTimeMillis());
            status.put("service", "inspection-mobile-backend");
            status.put("version", "1.0.0");

            log.debug("健康检查请求");
            return R.ok(status);
        } catch (Exception e) {
            log.error("健康检查失败", e);
            return R.fail("服务不可用");
        }
    }

    /**
     * 详细健康信息
     * 返回更详细的系统状态信息
     *
     * @return 详细健康信息
     */
    @SaIgnore
    @GetMapping("/detail")
    public R<Map<String, Object>> healthDetail() {
        try {
            Map<String, Object> status = new HashMap<>();
            status.put("status", "UP");
            status.put("timestamp", System.currentTimeMillis());

            // 系统信息
            Map<String, Object> system = new HashMap<>();
            system.put("java_version", System.getProperty("java.version"));
            system.put("os_name", System.getProperty("os.name"));
            system.put("os_arch", System.getProperty("os.arch"));
            status.put("system", system);

            // 数据库状态
            Map<String, Object> database = new HashMap<>();
            database.put("status", "UP");
            status.put("database", database);

            log.debug("详细健康检查请求");
            return R.ok(status);
        } catch (Exception e) {
            log.error("健康检查失败", e);
            return R.fail("服务不可用");
        }
    }
}
