package leaf.system.biz.role.controller;

import leaf.system.annotate.LoginToken;
import leaf.system.biz.role.domain.dto.SysRoleDTO;
import leaf.system.biz.role.service.SysRoleService;
import leaf.system.model.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 系统-角色模块 控制器
 *
 * @author LiuYF
 * @since 2026-09-16
 */
@RestController
@RequestMapping("/system/api/ls/role")
public class SysRoleController {
    @Autowired
    private SysRoleService service;

    /**
     * 获取单个
     *
     * @param id 数据标识
     * @return ApiResponse
     */
    @GetMapping("/get/{id}")
    @LoginToken(permissionKey = "lspk:ls:role:get")
    public ApiResponse get(@PathVariable String id) {
        return service.get(id);
    }

    /**
     * 分页
     *
     * @param dto SysRoleDTO
     * @return ApiResponse
     */
    @GetMapping("/getPage")
    @LoginToken(permissionKey = "lspk:ls:role:get")
    public ApiResponse getPage(SysRoleDTO dto) {
        return service.getPage(dto);
    }

    /**
     * 添加
     *
     * @param dto SysRoleDTO
     * @return ApiResponse 添加后的VO
     */
    @PostMapping("/add")
    @LoginToken(permissionKey = "lspk:ls:role:add")
    public ApiResponse add(@RequestBody @Validated SysRoleDTO dto) {
        return service.add(dto);
    }

    /**
     * 修改
     *
     * @param dto SysRoleDTO
     * @return ApiResponse
     */
    @PostMapping("/update")
    @LoginToken(permissionKey = "lspk:ls:role:update")
    public ApiResponse update(@RequestBody @Validated SysRoleDTO dto) {
        return service.update(dto);
    }

    /**
     * 删除
     *
     * @param id 数据标识
     * @return ApiResponse
     */
    @PostMapping("/delete/{id}")
    @LoginToken(permissionKey = "lspk:ls:role:delete")
    public ApiResponse delete(@PathVariable String id) {
        return service.delete(id);
    }
}
