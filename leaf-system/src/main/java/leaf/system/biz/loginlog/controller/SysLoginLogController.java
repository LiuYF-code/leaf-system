package leaf.system.biz.loginlog.controller;

import leaf.system.annotate.LoginToken;
import leaf.system.model.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;
import leaf.system.biz.loginlog.domain.dto.SysLoginLogDTO;
import leaf.system.biz.loginlog.service.SysLoginLogService;

/**
 * 系统-登录日志模块 控制器
 *
 * @author LiuYF
 * @since 2026-12-28
 */
@RestController
@RequestMapping("/system/api/ls/loginLog")
public class SysLoginLogController {
    @Autowired
    private SysLoginLogService service;

    /**
     * 获取单个
     *
     * @param id 数据标识
     * @return ApiResponse
     */
    @GetMapping("/get/{id}")
    @LoginToken(permissionKey = "lspk:ls:loginLog:get")
    public ApiResponse get(@PathVariable String id) {
        return service.get(id);
    }

    /**
     * 分页
     *
     * @param dto SysLoginLogDTO
     * @return ApiResponse
     */
    @GetMapping("/getPage")
    @LoginToken(permissionKey = "lspk:ls:loginLog:get")
    public ApiResponse getPage(SysLoginLogDTO dto) {
        return service.getPage(dto);
    }

    /**
     * 删除
     *
     * @param id 数据标识
     * @return ApiResponse
     */
    @PostMapping("/delete/{id}")
    @LoginToken(permissionKey = "lspk:ls:loginLog:delete")
    public ApiResponse delete(@PathVariable String id) {
        return service.delete(id);
    }
}
