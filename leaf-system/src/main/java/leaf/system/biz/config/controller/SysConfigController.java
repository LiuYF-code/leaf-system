package leaf.system.biz.config.controller;

import leaf.system.annotate.LoginToken;
import leaf.system.model.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import leaf.system.biz.config.domain.dto.SysConfigDTO;
import leaf.system.biz.config.service.SysConfigService;

import java.util.List;

/**
 * 系统-配置模块 控制器
 *
 * @author LiuYF
 * @since 2026-11-18
 */
@RestController
@RequestMapping("/system/api/ls/config")
public class SysConfigController {
    @Autowired
    private SysConfigService service;

    /**
     * 获取单个
     *
     * @param id 数据标识
     * @return ApiResponse
     */
    @GetMapping("/get/{id}")
    @LoginToken(permissionKey = "lspk:ls:config:get")
    public ApiResponse get(@PathVariable String id) {
        return service.get(id);
    }

    /**
     * 分页
     *
     * @return ApiResponse
     */
    @GetMapping("/getPage")
    @LoginToken(permissionKey = "lspk:ls:config:get")
    public ApiResponse getPage(SysConfigDTO dto) {
        return service.getPage(dto);
    }

    /**
     * 添加
     *
     * @param dto SysConfigDTO
     * @return ApiResponse 添加后的VO
     */
    @PostMapping("/add")
    @LoginToken(permissionKey = "lspk:ls:config:add")
    public ApiResponse add(@RequestBody @Validated SysConfigDTO dto) {
        return service.add(dto);
    }

    /**
     * 修改
     *
     * @param dto SysConfigDTO
     * @return ApiResponse
     */
    @PostMapping("/update")
    @LoginToken(permissionKey = "lspk:ls:config:update")
    public ApiResponse update(@RequestBody @Validated SysConfigDTO dto) {
        return service.update(dto);
    }

    /**
     * 删除
     *
     * @param id 数据标识
     * @return ApiResponse
     */
    @PostMapping("/delete/{id}")
    @LoginToken(permissionKey = "lspk:ls:config:delete")
    public ApiResponse delete(@PathVariable String id) {
        return service.delete(id);
    }

    /**
     * 获取配置Map
     *
     * @param keys keys
     * @return ApiResponse
     */
    @PostMapping("/getConfigMap")
    public ApiResponse getConfigMap(@RequestBody List<String> keys) {
        return service.getConfigMap(keys);
    }

    /**
     * 保存
     *
     * @param dto SysConfigDTO
     * @return ApiResponse
     */
    @PostMapping("/save")
    @LoginToken(permissionKey = "lspk:ls:config:save")
    public ApiResponse save(@RequestBody SysConfigDTO dto) {
        return service.save(dto);
    }
}
