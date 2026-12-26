package leaf.system.biz.codegeneration.controller;

import leaf.system.annotate.LoginToken;
import leaf.system.biz.codegeneration.domain.dto.SysCodeGenerationConfigDTO;
import leaf.system.biz.codegeneration.domain.dto.SysCodeGenerationDownloadDTO;
import leaf.system.biz.codegeneration.domain.dto.SysCodeGenerationGenCodeDTO;
import leaf.system.biz.codegeneration.service.SysCodeGenerationService;
import leaf.system.biz.devdoc.domain.dto.SysDBInfoDTO;
import leaf.system.model.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 系统-代码生成模块 控制器
 *
 * @author LiuYF
 * @since 2026-07-08
 */
@RestController
@RequestMapping("/system/api/ls/codeGeneration")
public class SysCodeGenerationController {
    @Autowired
    private SysCodeGenerationService service;

    /**
     * 获取数据库表格信息
     *
     * @param dto SysCodeGenerationDto
     * @return ApiResponse
     * @author LiuYF
     */
    @GetMapping("/getDBTableInfo")
    @LoginToken(permissionKey = "lspk:ls:codeGeneration:get")
    public ApiResponse getDBTableInfo(SysDBInfoDTO dto) {
        return service.getDBTableInfo(dto);
    }

    /**
     * 获取数据库表格字段信息
     *
     * @param tableName 表名
     * @return ApiResponse
     */
    @GetMapping("/getDBTableFieldInfo/{tableName}")
    @LoginToken(permissionKey = "lspk:ls:codeGeneration:get")
    public ApiResponse getDBTableFieldInfo(@PathVariable String tableName) {
        return service.getDBTableFieldInfo(tableName);
    }

    /**
     * 生成代码
     *
     * @param dto SysCodeGenerationGenCodeDto
     * @return ApiResponse
     */
    @PostMapping("/generationCode")
    @LoginToken(permissionKey = "lspk:ls:codeGeneration:gen")
    public ApiResponse generationCode(@RequestBody SysCodeGenerationGenCodeDTO dto) {
        return service.generationCode(dto);
    }

    /**
     * 获取配置
     *
     * @param tableName 表名
     * @return ApiResponse
     */
    @GetMapping("/getConfig")
    @LoginToken(permissionKey = "lspk:ls:codeGeneration:get")
    public ApiResponse getConfig(@RequestParam("tableName") String tableName) {
        return service.getConfig(tableName);
    }

    /**
     * 保存配置
     *
     * @param dto SysCodeGenerationConfigDTO
     * @return ApiResponse
     */
    @PostMapping("/saveConfig")
    @LoginToken(permissionKey = "lspk:ls:codeGeneration:gen")
    public ApiResponse saveConfig(@RequestBody SysCodeGenerationConfigDTO dto) {
        return service.saveConfig(dto.getTableName(), dto.getContent());
    }

    /**
     * 删除配置
     *
     * @param tableName 表名
     * @return ApiResponse
     */
    @PostMapping("/deleteConfig")
    @LoginToken(permissionKey = "lspk:ls:codeGeneration:gen")
    public ApiResponse deleteConfig(@RequestParam("tableName") String tableName) {
        return service.deleteConfig(tableName);
    }

    /**
     * 下载
     *
     * @param dto SysCodeGenerationGenCodeDto
     * @return ApiResponse
     */
    @PostMapping("/download")
    public void download(@RequestBody SysCodeGenerationDownloadDTO dto) {
        service.download(dto);
    }
}
