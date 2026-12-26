package leaf.system.biz.auth.domain.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 系统-认证模块 DTO
 *
 * @author LiuYF
 * @since 2026-05-29
 */
@Getter
@Setter
public class SysAuthDTO {
    /**
     * 是否保存登录状态
     */
    private Boolean isSaveLoginStatus = false;

    /**
     * 账号
     */
    private String account;

    /**
     * 密码
     */
    private String password;

    /**
     * 验证码参数
     */
    private String validateParam;

    /**
     * 验证码
     */
    private String captcha;
}
