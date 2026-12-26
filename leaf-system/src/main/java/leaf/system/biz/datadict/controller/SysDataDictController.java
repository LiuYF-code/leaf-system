package leaf.system.biz.datadict.controller;

import leaf.system.annotate.LoginToken;
import leaf.system.model.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import leaf.system.biz.datadict.domain.dto.SysDataDictDTO;
import leaf.system.biz.datadict.service.SysDataDictService;

/**
 * 系统-数据字典模块 控制器
 *
 * @author LiuYF
 * @since 2026-11-29
 */
@RestController
@RequestMapping("/system/api/ls/dataDict")
public class SysDataDictController {
    @Autowired
    private SysDataDictService service;

    /**
     * 获取单个
     *
     * @param id 数据标识
     * @return ApiResponse
     */
    @GetMapping("/get/{id}")
    @LoginToken(permissionKey = "lspk:ls:dataDict:get")
    public ApiResponse get(@PathVariable String id) {
        return service.get(id);
    }

    /**
     * 分页
     *
     * @return ApiResponse
     */
    @GetMapping("/getPage")
    @LoginToken(permissionKey = "lspk:ls:dataDict:get")
    public ApiResponse getPage(SysDataDictDTO dto) {
        return service.getPage(dto);
    }

    /**
     * 添加
     *
     * @param dto SysDataDictDTO
     * @return ApiResponse 添加后的VO
     */
    @PostMapping("/add")
    @LoginToken(permissionKey = "lspk:ls:dataDict:add")
    public ApiResponse add(@RequestBody @Validated SysDataDictDTO dto) {
        return service.add(dto);
    }

    /**
     * 修改
     *
     * @param dto SysDataDictDTO
     * @return ApiResponse
     */
    @PostMapping("/update")
    @LoginToken(permissionKey = "lspk:ls:dataDict:update")
    public ApiResponse update(@RequestBody @Validated SysDataDictDTO dto) {
        return service.update(dto);
    }

    /**
     * 删除
     *
     * @param id 数据标识
     * @return ApiResponse
     */
    @PostMapping("/delete/{id}")
    @LoginToken(permissionKey = "lspk:ls:dataDict:delete")
    public ApiResponse delete(@PathVariable String id) {
        return service.delete(id);
    }

    /**
     * 获取字典
     *
     * @param code 编码
     * @return ApiResponse
     */
    @GetMapping("/getDict")
    public ApiResponse getDict(@RequestParam("code") String code) {
        return ApiResponse.success(service.getDictByCode(code));
    }
}
