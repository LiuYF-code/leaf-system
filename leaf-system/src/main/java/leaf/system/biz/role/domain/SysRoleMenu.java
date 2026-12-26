package leaf.system.biz.role.domain;

import lombok.Getter;
import lombok.Setter;

/**
 * 系统-角色模块 实体类
 *
 * @author LiuYF
 * @since 2026-06-02
 */
@Getter
@Setter
public class SysRoleMenu {
    /**
     * 角色 ID
     */
    private String roleId;

    /**
     * 菜单 ID
     */
    private String menuId;
}
