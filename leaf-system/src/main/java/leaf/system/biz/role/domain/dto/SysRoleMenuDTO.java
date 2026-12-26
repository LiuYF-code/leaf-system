package leaf.system.biz.role.domain.dto;

import leaf.system.biz.role.domain.SysRoleMenu;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 系统-角色-菜单模块 DTO
 *
 * @author LiuYF
 * @since 2026-09-18
 */
@Getter
@Setter
public class SysRoleMenuDTO extends SysRoleMenu {
    /**
     * 菜单ID列表
     */
    List<String> menuList;
}
