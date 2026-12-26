package leaf.system.biz.user.domain;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

/**
 * 系统-用户模块 实体类
 *
 * @author LiuYF
 * @since 2026-05-29
 */
@Getter
@Setter
public class SysUser {
    /**
     * ID
     */
    private String id;

    /**
     * 部门ID
     */
    private Integer deptId;

    /**
     * 岗位ID
     */
    private Integer postId;

    /**
     * 名称
     */
    private String name;

    /**
     * 账号
     */
    private String account;

    /**
     * 密码
     */
    private String password;

    /**
     * 个性签名
     */
    private String personalSignature;

    /**
     * 头像
     */
    private String avatar;

    /**
     * 生日
     */
    private LocalDate birthday;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 电子邮箱
     */
    private String email;

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 身份证号
     */
    private String idcard;

    /**
     * 性别
     */
    private Integer sex;

    /**
     * 是否禁用
     */
    private Integer isDisable;

    /**
     * 登录IP
     */
    private String loginIp;

    /**
     * 登录时间
     */
    private String loginTime;

    /**
     * token版本
     */
    private String tokenVersion;
}
