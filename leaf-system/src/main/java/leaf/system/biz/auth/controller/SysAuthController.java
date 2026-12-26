package leaf.system.biz.auth.controller;

import leaf.system.core.SysUserManager;
import leaf.system.model.ApiResponse;
import leaf.system.biz.auth.domain.dto.SysAuthDTO;
import leaf.system.biz.auth.service.SysAuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 系统-认证模块 控制器
 *
 * @author LiuYF
 * @since 2026-11-28
 */
@RestController
@RequestMapping("/system/api/ls/auth")
public class SysAuthController {
    @Autowired
    private SysAuthService service;

    /**
     * 登录
     *
     * @param dto SysUserDTO
     * @return ApiResponse
     */
    @PostMapping("/login")
    public ApiResponse login(SysAuthDTO dto) {
        return service.login(dto);
    }

    /**
     * 退出登录
     *
     * @param dto SysUserDTO
     * @return ApiResponse
     */
    @GetMapping("/logout")
    public ApiResponse logout(SysAuthDTO dto) {
        SysUserManager.removeBackendLoginId();
        return ApiResponse.success();
    }

    /**
     * 获取登录信息
     *
     * @return ApiResponse
     */
    @GetMapping("/getLoginInfo")
    public ApiResponse getLoginInfo() {
        return service.getLoginInfo();
    }

    /**
     * 获取验证码
     *
     * @return ApiResponse
     */
    @GetMapping("/getValidateCode")
    public ApiResponse getValidateCode() {
        return service.getValidateCode();
    }

    /**
     * 检查验证码
     *
     * @param validateParam 验证码参数
     * @param text 验证码
     * @return ApiResponse
     */
    @GetMapping("/checkValidateCode")
    public ApiResponse checkValidateCode(
            @RequestParam(value = "validateParam") String validateParam,
            @RequestParam(value = "text") String text
    ) {
        int result = service.checkValidateCode(validateParam, text);

        return switch (result) {
            case 1 -> ApiResponse.success();
            case 3 -> ApiResponse.error("验证超时，请刷新验证码后重新验证");
            default -> ApiResponse.error("验证失败");
        };

    }
}
