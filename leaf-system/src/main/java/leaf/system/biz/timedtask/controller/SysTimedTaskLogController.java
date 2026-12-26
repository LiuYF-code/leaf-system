package leaf.system.biz.timedtask.controller;

import leaf.system.annotate.LoginToken;
import leaf.system.model.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import leaf.system.biz.timedtask.domain.dto.SysTimedTaskLogDTO;
import leaf.system.biz.timedtask.service.SysTimedTaskLogService;

import java.util.List;

/**
 * 系统-定时任务日志模块 控制器
 *
 * @author LiuYF
 * @since 2026-11-24
 */
@RestController
@RequestMapping("/system/api/ls/timedTaskLog")
public class SysTimedTaskLogController {
    @Autowired
    private SysTimedTaskLogService service;

    /**
     * 获取单个
     *
     * @param id 数据标识
     * @return ApiResponse
     */
    @GetMapping("/get/{id}")
    @LoginToken(permissionKey = "lspk:ls:timedTask:log:get")
    public ApiResponse get(@PathVariable String id) {
        return service.get(id);
    }

    /**
     * 分页
     *
     * @return ApiResponse
     */
    @GetMapping("/getPage")
    @LoginToken(permissionKey = "lspk:ls:timedTask:log:get")
    public ApiResponse getPage(SysTimedTaskLogDTO dto) {
        return service.getPage(dto);
    }

    /**
     * 批量删除
     *
     * @param ids 数据标识
     * @return ApiResponse
     */
    @PostMapping("/batchDelete")
    @LoginToken(permissionKey = "lspk:ls:timedTask:log:delete")
    public ApiResponse delete(@RequestBody List<String> ids) {
        return service.batchDelete(ids);
    }
}
