package leaf.system.biz.dept.controller;

import leaf.system.annotate.LoginToken;
import leaf.system.model.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;
import leaf.system.biz.dept.domain.dto.SysDeptDTO;
import leaf.system.biz.dept.service.SysDeptService;

/**
 * 系统-部门模块 控制器
 *
 * @author LiuYF
 * @since 2026-12-22
 */
@RestController
@RequestMapping("/system/api/ls/dept")
public class SysDeptController {
    @Autowired
    private SysDeptService service;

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
     * 树
     *
     * @param dto SysDeptDTO
     * @return ApiResponse
     */
    @GetMapping("/getTree")
    public ApiResponse getTree(SysDeptDTO dto) {
        return service.getTree(dto);
    }

    /**
     * 添加
     *
     * @param dto SysDeptDTO
     * @return ApiResponse 添加后的VO
     */
    @PostMapping("/add")
    @LoginToken(permissionKey = "lspk:ls:post:add")
    public ApiResponse add(@RequestBody @Validated SysDeptDTO dto) {
        return service.add(dto);
    }

    /**
     * 修改
     *
     * @param dto SysDeptDTO
     * @return ApiResponse
     */
    @PostMapping("/update")
    @LoginToken(permissionKey = "lspk:ls:post:update")
    public ApiResponse update(@RequestBody @Validated SysDeptDTO dto) {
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
}
