package leaf.system.biz.datadict.controller;

import leaf.system.annotate.LoginToken;
import leaf.system.biz.datadict.domain.dto.SysDataDictItemDTO;
import leaf.system.biz.datadict.service.SysDataDictItemService;
import leaf.system.model.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 系统-数据字典项模块 控制器
 *
 * @author LiuYF
 * @since 2026-11-29
 */
@RestController
@RequestMapping("/system/api/ls/dataDictItem")
public class SysDataDictItemController {
    @Autowired
    private SysDataDictItemService service;

    /**
     * 列表
     *
     * @return ApiResponse
     */
    @GetMapping("/getList")
    @LoginToken(permissionKey = "lspk:ls:dataDict:item:get")
    public ApiResponse getList(SysDataDictItemDTO dto) {
        return service.getList(dto);
    }

    /**
     * 添加
     *
     * @param dto SysDataDictItemDTO
     * @return ApiResponse 添加后的VO
     */
    @PostMapping("/add")
    @LoginToken(permissionKey = "lspk:ls:dataDict:item:add")
    public ApiResponse add(@RequestBody @Validated SysDataDictItemDTO dto) {
        return service.add(dto);
    }

    /**
     * 修改
     *
     * @param dto SysDataDictItemDTO
     * @return ApiResponse
     */
    @PostMapping("/update")
    @LoginToken(permissionKey = "lspk:ls:dataDict:item:update")
    public ApiResponse update(@RequestBody @Validated SysDataDictItemDTO dto) {
        return service.update(dto);
    }

    /**
     * 删除
     *
     * @param id 数据标识
     * @return ApiResponse
     */
    @PostMapping("/delete/{id}")
    @LoginToken(permissionKey = "lspk:ls:dataDict:item:delete")
    public ApiResponse delete(@PathVariable String id) {
        return service.delete(id);
    }
}
