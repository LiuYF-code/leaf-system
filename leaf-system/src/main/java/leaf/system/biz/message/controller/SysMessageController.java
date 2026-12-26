package leaf.system.biz.message.controller;

import leaf.system.annotate.LoginToken;
import leaf.system.biz.message.service.SysMessageUserService;
import leaf.system.core.SysUserManager;
import leaf.system.model.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;
import leaf.system.biz.message.domain.dto.SysMessageDTO;
import leaf.system.biz.message.service.SysMessageService;

/**
 * 系统-消息模块 控制器
 *
 * @author LiuYF
 * @since 2026-12-08
 */
@RestController
@RequestMapping("/system/api/ls/message")
public class SysMessageController {
    @Autowired
    private SysMessageService service;
    @Autowired
    private SysMessageUserService messageUserService;

    /**
     * 获取我的消息
     *
     * @param id 数据标识
     * @return ApiResponse
     */
    @GetMapping("/getMyMessage/{id}")
    @LoginToken
    public ApiResponse getMyMessage(@PathVariable String id) {
        return service.getMyMessage(id);
    }

    /**
     * 获取我的消息
     *
     * @return ApiResponse
     */
    @GetMapping("/getMyMessageCount")
    @LoginToken
    public ApiResponse getMyMessageCount() {
        return service.getMyMessageCount();
    }

    /**
     * 获取我的消息数量
     *
     * @param dto SysMessageDTO
     * @return ApiResponse
     */
    @GetMapping("/getMyMessageList")
    @LoginToken
    public ApiResponse getMyMessageList(SysMessageDTO dto) {
        return service.getMyMessageList(dto);
    }

    /**
     * 删除我的消息
     *
     * @param id 数据标识
     * @return ApiResponse
     */
    @GetMapping("/deleteMyMessage/{id}")
    @LoginToken
    public ApiResponse deleteMyMessage(@PathVariable String id) {
        messageUserService.update(SysUserManager.getLoginId(), id, true, false);
        return ApiResponse.success();
    }

    /**
     * 获取单个
     *
     * @param id 数据标识
     * @return ApiResponse
     */
    @GetMapping("/get/{id}")
    @LoginToken(permissionKey = "lspk:ls:message:get")
    public ApiResponse get(@PathVariable String id) {
        return service.get(id);
    }

    /**
     * 分页
     *
     * @return ApiResponse
     */
    @GetMapping("/getPage")
    @LoginToken(permissionKey = "lspk:ls:message:get")
    public ApiResponse getPage(SysMessageDTO dto) {
        return service.getPage(dto);
    }

    /**
     * 添加
     *
     * @param dto SysMessageDTO
     * @return ApiResponse 添加后的VO
     */
    @PostMapping("/add")
    @LoginToken(permissionKey = "lspk:ls:message:add")
    public ApiResponse add(@RequestBody @Validated SysMessageDTO dto) {
        return service.add(dto);
    }

    /**
     * 修改
     *
     * @param dto SysMessageDTO
     * @return ApiResponse
     */
    @PostMapping("/update")
    @LoginToken(permissionKey = "lspk:ls:message:update")
    public ApiResponse update(@RequestBody @Validated SysMessageDTO dto) {
        return service.update(dto);
    }

    /**
     * 删除
     *
     * @param id 数据标识
     * @return ApiResponse
     */
    @PostMapping("/delete/{id}")
    @LoginToken(permissionKey = "lspk:ls:message:delete")
    public ApiResponse delete(@PathVariable String id) {
        return service.delete(id);
    }
}
