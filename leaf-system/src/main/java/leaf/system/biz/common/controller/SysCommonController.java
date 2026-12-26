package leaf.system.biz.common.controller;

import jakarta.servlet.http.Part;
import leaf.system.biz.common.service.SysCommonService;
import leaf.system.util.HttpUtil;
import leaf.system.model.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 系统-通用模块 控制器
 *
 * @author LiuYF
 * @since 2026-07-07
 */
@RestController
@RequestMapping("/system/api/ls/common")
public class SysCommonController {
    @Autowired
    private SysCommonService service;

    /**
     * 上传文件
     *
     * @param isOldName 是否使用上传文件原来的名称
     * @param isTemp 是否临时文件
     * @return ApiResponse
     */
    @PostMapping("/upload")
    public ApiResponse upload(
            @RequestParam(value = "isOldName", required = false, defaultValue = "false") boolean isOldName,
            @RequestParam(value = "isTemp", required = false, defaultValue = "false") boolean isTemp
    ) {
        Part file;

        try {
            file = HttpUtil.request().getPart("file");
        } catch (Exception e) {
            file = null;
        }

        return service.upload(isOldName, isTemp, file);
    }
}
