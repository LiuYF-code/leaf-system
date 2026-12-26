package leaf.system.biz.devdoc.controller;

import leaf.system.annotate.LoginToken;
import leaf.system.biz.devdoc.service.SysDevDocService;
import leaf.system.model.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 系统-开发文档模块 控制器
 *
 * @author LiuYF
 * @since 2026-12-26
 */
@RestController
@RequestMapping("/system/api/ls/devDoc")
public class SysDevDocController {
    @Autowired
    private SysDevDocService service;

    /**
     * 获取数据库信息
     *
     * @return ApiResponse
     */
    @GetMapping("/getDBInfo")
    @LoginToken(permissionKey = "lspk:ls:devDoc:get")
    public ApiResponse getDBInfo() {
        return service.getDBInfo();
    }
}
