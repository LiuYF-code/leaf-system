package leaf.system.biz.cache.controller;

import leaf.system.annotate.LoginToken;
import leaf.system.biz.cache.service.SysRedisService;
import leaf.system.model.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 系统-缓存模块-Redis 控制器
 *
 * @author LiuYF
 * @since 2026-11-30
 */
@RestController
@RequestMapping("/system/api/ls/cache/redis")
@RequiredArgsConstructor
public class SysRedisController {
    private final SysRedisService redisService;

    /**
     * 获取 Redis 监控信息
     *
     * @return ApiResponse
     */
    @GetMapping("/getRedisMonitoringInfo")
    @LoginToken(permissionKey = "lspk:ls:cache:get")
    public ApiResponse getRedisMonitoringInfo() {
        return redisService.getRedisMonitoringInfo();
    }
}
