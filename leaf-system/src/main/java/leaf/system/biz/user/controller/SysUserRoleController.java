package leaf.system.biz.user.controller;

import leaf.system.annotate.LoginToken;
import leaf.system.biz.user.domain.dto.SysUserRoleDTO;
import leaf.system.biz.user.service.SysUserRoleService;
import leaf.system.model.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 系统-用户-角色模块 控制器
 *
 * @author LiuYF
 * @since 2026-10-29
 */
@RestController
@RequestMapping("/system/api/ls/userRole")
public class SysUserRoleController {
    @Autowired
    private SysUserRoleService service;

    /**
     * 批量添加
     *
     * @param dto SysRoleMenuDTO
     * @return ApiResponse
     */
    @PostMapping("/batchAdd")
    @LoginToken(permissionKey = "lspk:ls:role:addUser")
    public ApiResponse batchAdd(@RequestBody SysUserRoleDTO dto) {
        return service.batchAdd(dto);
    }

    /**
     * 批量删除
     *
     * @param dto SysRoleMenuDTO
     * @return ApiResponse
     */
    @PostMapping("/batchDelete")
    @LoginToken(permissionKey = "lspk:ls:role:deleteUser")
    public ApiResponse batchDelete(@RequestBody SysUserRoleDTO dto) {
        return service.batchDelete(dto);
    }
}
