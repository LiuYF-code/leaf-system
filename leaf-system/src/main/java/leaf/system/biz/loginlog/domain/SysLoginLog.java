package leaf.system.biz.loginlog.domain;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 系统-登录日志模块 实体类
 *
 * @author LiuYF
 * @since 2026-12-28
 */
@Getter
@Setter
public class SysLoginLog {
    /**
     * ID
     */
    private String id;

    /**
     * 用户ID
     */
    private String userId;

    /**
     * 账号
     */
    private String account;

    /**
     * 登录时间
     */
    private LocalDateTime loginTime;

    /**
     * 登录IP
     */
    private String loginIp;

    /**
     * 登录IP地区
     */
    private String loginIpRegion;

    /**
     * user-agent
     */
    private String userAgent;

    /**
     * 结果
     */
    private String result;

    /**
     * 备注
     */
    private String memo;
}
