package leaf.system.biz.user.controller;

import leaf.system.biz.user.domain.dto.SysUserDTO;
import leaf.system.biz.user.service.SysUserService;
import leaf.system.model.ApiResponse;
import leaf.system.annotate.LoginToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 系统-用户模块 控制器
 *
 * @author LiuYF
 * @since 2026-05-27
 */
@RestController
@RequestMapping("/system/api/ls/user")
public class SysUserController {
    @Autowired
    private SysUserService service;

    /**
     * 获取单个
     *
     * @param id 数据标识
     * @return ApiResponse
     */
    @GetMapping("/get/{id}")
    @LoginToken(permissionKey = "lspk:ls:user:get")
    public ApiResponse get(@PathVariable String id) {
        return service.get(id);
    }

    /**
     * 分页
     *
     * @param dto SysUserDTO
     * @return ApiResponse
     */
    @GetMapping("/getPage")
    @LoginToken(permissionKey = "lspk:ls:user:get")
    public ApiResponse getPage(SysUserDTO dto) {
        return service.getPage(dto);
    }

    /**
     * 添加
     *
     * @param dto SysUserDTO
     * @return ApiResponse po
     */
    @PostMapping("/add")
    @LoginToken(permissionKey = "lspk:ls:user:add")
    public ApiResponse add(@RequestBody @Validated SysUserDTO dto) {
        return service.add(dto);
    }

    /**
     * 修改
     *
     * @param dto SysUserDTO
     * @return ApiResponse
     */
    @PostMapping("/update")
    @LoginToken(permissionKey = "lspk:ls:user:update")
    public ApiResponse update(@RequestBody @Validated SysUserDTO dto) {
        return service.update(dto);
    }

    /**
     * 删除
     *
     * @param id 数据标识
     * @return ApiResponse
     */
    @PostMapping("/delete/{id}")
    @LoginToken(permissionKey = "lspk:ls:user:delete")
    public ApiResponse delete(@PathVariable String id) {
        return service.delete(id);
    }

    /**
     * 批量删除
     *
     * @param dto SysUserDTO
     * @return ApiResponse
     */
    @PostMapping("/batchDelete")
    @LoginToken(permissionKey = "lspk:ls:user:delete")
    public ApiResponse batchDelete(@RequestBody SysUserDTO dto) {
        return service.batchDelete(dto);
    }

    /**
     * 修改是否禁用
     *
     * @param dto SysUserDTO
     * @return ApiResponse
     */
    @PostMapping("/updateIsDisable")
    @LoginToken(permissionKey = "lspk:ls:user:update:isDisable")
    public ApiResponse updateIsDisable(SysUserDTO dto) {
        return service.updateIsDisable(dto);
    }

    /**
     * 重置密码
     *
     * @param dto SysUserDTO
     * @return ApiResponse
     */
    @PostMapping("/resetPwd")
    @LoginToken(permissionKey = "lspk:ls:user:resetPwd")
    public ApiResponse resetPwd(SysUserDTO dto) {
        return service.resetPwd(dto);
    }

    /**
     * 修改个人信息
     *
     * @param dto SysUserDTO
     * @return ApiResponse
     */
    @PostMapping("/updatePersonal")
    @LoginToken(permissionKey = "lspk:ls:function:updatePersonalInfo")
    public ApiResponse updatePersonal(SysUserDTO dto) {
        return service.updatePersonal(dto);
    }

    /**
     * 修改密码
     *
     * @param dto SysUserDTO
     * @return ApiResponse
     */
    @PostMapping("/updatePassword")
    @LoginToken(permissionKey = "lspk:ls:function:updatePersonalInfo")
    public ApiResponse updatePassword(SysUserDTO dto) {
        return service.updatePassword(dto);
    }

    /**
     * 修改头像
     *
     * @param dto SysUserDTO
     * @return ApiResponse
     */
    @PostMapping("/updateAvatar")
    @LoginToken(permissionKey = "lspk:ls:function:updatePersonalInfo")
    public ApiResponse updateAvatar(SysUserDTO dto) {
        return service.updateAvatar(dto);
    }
}
