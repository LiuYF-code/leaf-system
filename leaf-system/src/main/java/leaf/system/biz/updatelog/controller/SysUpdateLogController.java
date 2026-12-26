package leaf.system.biz.updatelog.controller;

import leaf.system.annotate.LoginToken;
import leaf.system.model.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;
import leaf.system.biz.updatelog.domain.dto.SysUpdateLogDTO;
import leaf.system.biz.updatelog.service.SysUpdateLogService;

/**
 * 系统-更新日志模块 控制器
 *
 * @author LiuYF 
 * @since 2026-12-26
 */
@RestController
@RequestMapping("/system/api/ls/updateLog")
public class SysUpdateLogController {
    @Autowired
    private SysUpdateLogService service;

    /**
     * 获取单个
     *
     * @param id 数据标识
     * @return ApiResponse
     */
    @GetMapping("/get/{id}")
    @LoginToken(permissionKey = "lspk:ls:updateLog:get")
    public ApiResponse get(@PathVariable String id) {
        return service.get(id);
    }

    /**
     * 分页
     *
     * @param dto SysUpdateLogDTO
     * @return ApiResponse
     */
    @GetMapping("/getPage")
    @LoginToken(permissionKey = "lspk:ls:updateLog:get")
    public ApiResponse getPage(SysUpdateLogDTO dto) {
        return service.getPage(dto);
    }

    /**
     * 添加
     *
     * @param dto SysUpdateLogDTO
     * @return ApiResponse 添加后的VO
     */
    @PostMapping("/add")
    @LoginToken(permissionKey = "lspk:ls:updateLog:add")
    public ApiResponse add(@RequestBody @Validated SysUpdateLogDTO dto) {
        return service.add(dto);
    }

    /**
     * 修改
     *
     * @param dto SysUpdateLogDTO
     * @return ApiResponse
     */
    @PostMapping("/update")
    @LoginToken(permissionKey = "lspk:ls:updateLog:update")
    public ApiResponse update(@RequestBody @Validated SysUpdateLogDTO dto) {
        return service.update(dto);
    }

    /**
     * 删除
     *
     * @param id 数据标识
     * @return ApiResponse
     */
    @PostMapping("/delete/{id}")
    @LoginToken(permissionKey = "lspk:ls:updateLog:delete")
    public ApiResponse delete(@PathVariable String id) {
        return service.delete(id);
    }
}
