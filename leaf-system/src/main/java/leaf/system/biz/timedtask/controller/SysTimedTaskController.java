package leaf.system.biz.timedtask.controller;

import leaf.system.annotate.LoginToken;
import leaf.system.model.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import leaf.system.biz.timedtask.domain.dto.SysTimedTaskDTO;
import leaf.system.biz.timedtask.service.SysTimedTaskService;

/**
 * 系统-定时任务模块 控制器
 *
 * @author LiuYF
 * @since 2026-11-21
 */
@RestController
@RequestMapping("/system/api/ls/timedTask")
public class SysTimedTaskController {
    @Autowired
    private SysTimedTaskService service;

    /**
     * 获取单个
     *
     * @param id 数据标识
     * @return ApiResponse
     */
    @GetMapping("/get/{id}")
    @LoginToken(permissionKey = "lspk:ls:timedTask:get")
    public ApiResponse get(@PathVariable String id) {
        return service.get(id);
    }

    /**
     * 分页
     *
     * @return ApiResponse
     */
    @GetMapping("/getPage")
    @LoginToken(permissionKey = "lspk:ls:timedTask:get")
    public ApiResponse getPage(SysTimedTaskDTO dto) {
        return service.getPage(dto);
    }

    /**
     * 添加
     *
     * @param dto SysTimedTaskDTO
     * @return ApiResponse 添加后的VO
     */
    @PostMapping("/add")
    @LoginToken(permissionKey = "lspk:ls:timedTask:add")
    public ApiResponse add(@RequestBody SysTimedTaskDTO dto) {
        return service.add(dto);
    }

    /**
     * 修改
     *
     * @param dto SysTimedTaskDTO
     * @return ApiResponse
     */
    @PostMapping("/update")
    @LoginToken(permissionKey = "lspk:ls:timedTask:update")
    public ApiResponse update(@RequestBody SysTimedTaskDTO dto) {
        return service.update(dto);
    }

    /**
     * 删除
     *
     * @param id 数据标识
     * @return ApiResponse
     */
    @PostMapping("/delete/{id}")
    @LoginToken(permissionKey = "lspk:ls:timedTask:delete")
    public ApiResponse delete(@PathVariable String id) {
        return service.delete(id);
    }

    /**
     * 执行
     *
     * @param id 数据标识
     * @return ApiResponse
     */
    @PostMapping("/execute/{id}")
    @LoginToken(permissionKey = "lspk:ls:timedTask:exec")
    public ApiResponse execute(@PathVariable String id) {
        return service.execute(id);
    }
}
