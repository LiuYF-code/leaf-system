package leaf.system.biz.user.domain;

import lombok.Getter;
import lombok.Setter;

/**
 * 系统-用户-角色模块 实体类
 *
 * @author LiuYF
 * @since 2026-06-01
 */
@Getter
@Setter
public class SysUserRole {
    /**
     * 用户 ID
     */
    private String userId;

    /**
     * 角色 ID
     */
    private String roleId;
}
