package leaf.system.biz.role.controller;

import leaf.system.annotate.LoginToken;
import leaf.system.biz.role.domain.dto.SysRoleMenuDTO;
import leaf.system.biz.role.service.SysRoleMenuService;
import leaf.system.model.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 系统-角色-菜单模块 控制器
 *
 * @author LiuYF
 * @since 2026-09-18
 */
@RestController
@RequestMapping("/system/api/ls/roleMenu")
public class SysRoleMenuController {
    @Autowired
    private SysRoleMenuService service;

    /**
     * 获取权限key列表
     *
     * @return ApiResponse
     */
    @GetMapping("/getPermissionKeyList")
    public ApiResponse getPermissionKeyList() {
        return service.getPermissionKeyList();
    }

    /**
     * 通过角色ID获取菜单ID列表
     *
     * @param id 角色ID
     * @return ApiResponse 菜单ID列表
     */
    @GetMapping("/getMenuIdListByRoleId")
    public ApiResponse getMenuIdListByRoleId(@RequestParam("id") String id) {
        return service.getMenuIdListByRoleId(id);
    }

    /**
     * 保存角色菜单
     *
     * @param dto SysRoleMenuDTO
     * @return ApiResponse
     */
    @PostMapping("/saveRoleMenuByRoleId")
    @LoginToken(permissionKey = "lspk:ls:role:permission")
    public ApiResponse saveRoleMenuByRoleId(@RequestBody SysRoleMenuDTO dto) {
        return service.saveRoleMenuByRoleId(dto);
    }
}
