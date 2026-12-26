package leaf.system.biz.user.domain.dto;

import jakarta.validation.constraints.*;
import leaf.system.biz.user.domain.SysUser;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 系统-用户模块 DTO
 *
 * @author LiuYF
 * @since 2026-05-29
 */
@Getter
@Setter
public class SysUserDTO extends SysUser {
    /**
     * 用户ID列表
     */
    private List<String> idList;

    /**
     * 角色ID列表
     */
    private List<String> roleIdList;

    /**
     * 角色ID
     */
    private String roleId;

    /**
     * 排除角色ID
     */
    private String notRoleId;

    /**
     * 部门ID路径
     */
    private String deptIdPath;

    /**
     * 原密码
     */
    private String oldPassword;

    /**
     * 是否等于条件
     */
    private Boolean isEqual = false;

    /**
     * 名称
     */
    @Size(max = 100)
    @NotEmpty
    private String name;

    /**
     * 账号
     */
    @Size(max = 100)
    @NotEmpty
    private String account;

    /**
     * 密码
     */
    @Size(max = 100)
    private String password;

    /**
     * 个性签名
     */
    @Size(max = 500)
    private String personalSignature;

    /**
     * 个性签名
     */
    @Size(max = 500)
    private String avatar;

    /**
     * 手机号
     */
    @Size(max = 100)
    private String phone;

    /**
     * 电子邮箱
     */
    @Size(max = 300)
    private String email;

    /**
     * 真实姓名
     */
    @Size(max = 100)
    private String realName;

    /**
     * 身份证号
     */
    @Size(max = 50)
    private String idcard;

    /**
     * 性别
     */
    @Min(1)
    @Max(3)
    private Integer sex;

    /**
     * 是否禁用
     */
    @Min(0)
    @Max(1)
    @NotNull
    private Integer isDisable;

    // ========== 分页/排序属性 ==========
    /**
     * 页号
     */
    private Integer pageNum = 1;

    /**
     * 页大小
     */
    private Integer pageSize = 10;

    /**
     * 排序字段
     */
    private String sortColum;

    /**
     * 排序
     */
    private String sortOrder;
}
