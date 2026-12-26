package leaf.system.biz.post.controller;

import leaf.system.annotate.LoginToken;
import leaf.system.model.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;
import leaf.system.biz.post.domain.dto.SysPostDTO;
import leaf.system.biz.post.service.SysPostService;

/**
 * 系统-岗位模块 控制器
 *
 * @author LiuYF
 * @since 2026-12-21
 */
@RestController
@RequestMapping("/system/api/ls/post")
public class SysPostController {
    @Autowired
    private SysPostService service;

    /**
     * 获取单个
     *
     * @param id 数据标识
     * @return ApiResponse
     */
    @GetMapping("/get/{id}")
    @LoginToken(permissionKey = "lspk:ls:post:get")
    public ApiResponse get(@PathVariable String id) {
        return service.get(id);
    }

    /**
     * 分页
     *
     * @return ApiResponse
     */
    @GetMapping("/getPage")
    @LoginToken(permissionKey = "lspk:ls:post:get")
    public ApiResponse getPage(SysPostDTO dto) {
        return service.getPage(dto);
    }

    /**
     * 列表
     *
     * @return ApiResponse
     */
    @GetMapping("/getList")
    public ApiResponse getList() {
        return service.getList();
    }

    /**
     * 添加
     *
     * @param dto SysPostDTO
     * @return ApiResponse 添加后的VO
     */
    @PostMapping("/add")
    @LoginToken(permissionKey = "lspk:ls:post:add")
    public ApiResponse add(@RequestBody @Validated SysPostDTO dto) {
        return service.add(dto);
    }

    /**
     * 修改
     *
     * @param dto SysPostDTO
     * @return ApiResponse
     */
    @PostMapping("/update")
    @LoginToken(permissionKey = "lspk:ls:post:update")
    public ApiResponse update(@RequestBody @Validated SysPostDTO dto) {
        return service.update(dto);
    }

    /**
     * 删除
     *
     * @param id 数据标识
     * @return ApiResponse
     */
    @PostMapping("/delete/{id}")
    @LoginToken(permissionKey = "lspk:ls:post:delete")
    public ApiResponse delete(@PathVariable String id) {
        return service.delete(id);
    }

    /**
     * 排序
     *
     * @param dto SysMenuDTO
     * @return ApiResponse
     */
    @PostMapping("/sort")
    @LoginToken(permissionKey = "lspk:ls:post:sort")
    public ApiResponse sort(@RequestBody SysPostDTO dto) {
        return service.sort(dto);
    }
}
