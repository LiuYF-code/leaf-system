package leaf.system.biz.user.domain.dto;

import leaf.system.biz.user.domain.SysUserRole;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 系统-用户-角色模块 DTO
 *
 * @author LiuYF
 * @since 2026-10-29
 */
@Getter
@Setter
public class SysUserRoleDTO extends SysUserRole {
    /**
     * 用户ID列表
     */
    List<String> userIdList;
}
