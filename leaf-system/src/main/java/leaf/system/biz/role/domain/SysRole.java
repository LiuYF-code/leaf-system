package leaf.system.biz.role.domain;

import lombok.Getter;
import lombok.Setter;

/**
 * 系统-角色模块 实体类
 *
 * @author LiuYF
 * @since 2026-06-01
 */
@Getter
@Setter
public class SysRole {
    /**
     * ID
     */
    private String id;

    /**
     * 角色名称
     */
    private String roleName;

    /**
     * 数据范围
     */
    private String dataScope;

    /**
     * 是否可以登录后台
     */
    private String isAllowLoginBackend;

    /**
     * 是否禁用
     */
    private String isDisable;

    /**
     * 备注
     */
    private String memo;
}
