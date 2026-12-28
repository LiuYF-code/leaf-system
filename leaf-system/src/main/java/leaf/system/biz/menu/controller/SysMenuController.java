package leaf.system.biz.menu.controller;

import leaf.system.biz.menu.domain.dto.SysMenuDTO;
import leaf.system.biz.menu.service.SysMenuService;
import leaf.system.model.ApiResponse;
import leaf.system.annotate.LoginToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 系统-菜单模块 控制器
 *
 * @author LiuYF
 * @since 2026-05-27
 */
@RestController
@RequestMapping("/system/api/ls/menu")
public class SysMenuController {
    @Autowired
    private SysMenuService service;

    /**
     * 获取角色菜单树
     *
     * @return ApiResponse
     */
    @GetMapping("/getRoleMenuTree")
    @LoginToken
    public ApiResponse getRoleMenuTree() {
        return service.getRoleMenuTree();
    }

    /**
     * 获取单个
     *
     * @param id 数据标识
     * @return ApiResponse
     */
    @GetMapping("/get/{id}")
    @LoginToken(permissionKey = "lspk:ls:menu:get")
    public ApiResponse get(@PathVariable String id) {
        return service.get(id);
    }

    /**
     * 获取分页
     *
     * @param dto SysMenuDTO
     * @return ApiResponse
     */
    @GetMapping("/getPage")
    @LoginToken(permissionKey = "lspk:ls:menu:get")
    public ApiResponse getPage(SysMenuDTO dto) {
        return service.getPage(dto);
    }

    /**
     * 添加
     *
     * @param dto SysMenuDTO
     * @return ApiResponse 添加后的VO
     */
    @PostMapping("/add")
    @LoginToken(permissionKey = "lspk:ls:menu:add")
    public ApiResponse add(@RequestBody @Validated SysMenuDTO dto) {
        return service.add(dto);
    }

    /**
     * 修改
     *
     * @param dto SysMenuDTO
     * @return ApiResponse
     */
    @PostMapping("/update")
    @LoginToken(permissionKey = "lspk:ls:menu:update")
    public ApiResponse update(@RequestBody @Validated SysMenuDTO dto) {
        return service.update(dto);
    }

    /**
     * 删除
     *
     * @param id 数据标识
     * @return ApiResponse
     */
    @PostMapping("/delete/{id}")
    @LoginToken(permissionKey = "lspk:ls:menu:delete")
    public ApiResponse delete(@PathVariable String id) {
        return service.delete(id);
    }

    /**
     * 修改是否显示
     *
     * @param dto SysMenuDTO
     * @return ApiResponse
     */
    @PostMapping("/updateIsShow")
    @LoginToken(permissionKey = "lspk:ls:menu:update:isShow")
    public ApiResponse updateIsShow(@RequestBody SysMenuDTO dto) {
        return service.updateIsShow(dto);
    }

    /**
     * 排序
     *
     * @param dto SysMenuDTO
     * @return ApiResponse
     */
    @PostMapping("/sort")
    @LoginToken(permissionKey = "lspk:ls:menu:sort")
    public ApiResponse sort(
            @RequestParam("isUpdateParent") Boolean isUpdateParent,
            @RequestBody SysMenuDTO dto) {
        return service.sort(isUpdateParent, dto);
    }

    /**
     * 获取树
     *
     * @return ApiResponse
     */
    @GetMapping("/getTree")
    @LoginToken(permissionKey = "lspk:ls:menu:get")
    public ApiResponse getTree() {
        return service.getTree();
    }
}
