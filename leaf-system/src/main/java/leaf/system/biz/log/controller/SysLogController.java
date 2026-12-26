package leaf.system.biz.log.controller;

import leaf.system.annotate.LoginToken;
import leaf.system.biz.log.domain.dto.SysLogDTO;
import leaf.system.biz.log.service.SysLogService;
import leaf.system.core.SysLog;
import leaf.system.model.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 系统-日志模块 控制器
 *
 * @author LiuYF
 * @since 2026-09-20
 */
@RestController
@RequestMapping("/system/api/ls/log")
public class SysLogController {
    @Autowired
    private SysLogService service;

    /**
     * 获取日志
     *
     * @return ApiResponse
     */
    @GetMapping("/getLog")
    @LoginToken(permissionKey = "lspk:ls:log:get")
    public ApiResponse getLog() {
        return service.getLog();
    }

    /**
     * 删除
     *
     * @return ApiResponse
     */
    @PostMapping("/delete")
    @LoginToken(permissionKey = "lspk:ls:log:delete")
    public ApiResponse delete(SysLogDTO dto) {
        return service.delete(dto);
    }

    /**
     * 重命名
     *
     * @return ApiResponse
     */
    @PostMapping("/rename")
    @LoginToken(permissionKey = "lspk:ls:log:rename")
    public ApiResponse rename(SysLogDTO dto) {
        return service.rename(dto);
    }
}
