package leaf.system.biz.server.controller;

import leaf.system.annotate.LoginToken;
import leaf.system.biz.server.service.SysServerService;
import leaf.system.model.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 系统-服务器监控模块 控制器
 *
 * @author LiuYF
 * @since 2026-11-21
 */
@RestController
@RequestMapping("/system/api/ls/server")
public class SysServerController {
    @Autowired
    private SysServerService service;

    /**
     * 获取服务器信息
     *
     * @return ApiResponse
     */
    @GetMapping("/getServerInfo")
    @LoginToken(permissionKey = "lspk:ls:server:get")
    public ApiResponse getServerInfo() {
        return service.getServerInfo();
    }

    /**
     * 获取CPU信息
     *
     * @return ApiResponse
     */
    @GetMapping("/getCpuInfo")
    @LoginToken(permissionKey = "lspk:ls:server:get")
    public ApiResponse getCpuInfo() {
        return service.getCpuInfo();
    }

    /**
     * 获取内存信息
     *
     * @return ApiResponse
     */
    @GetMapping("/getMemoryInfo")
    @LoginToken(permissionKey = "lspk:ls:server:get")
    public ApiResponse getMemoryInfo() {
        return service.getMemoryInfo();
    }
}
