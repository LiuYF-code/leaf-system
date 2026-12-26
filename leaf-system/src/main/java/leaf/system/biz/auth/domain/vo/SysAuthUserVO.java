package leaf.system.biz.auth.domain.vo;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 系统-认证模块 认证用户 VO
 *
 * @author LiuYF
 * @since 2026-12-21
 */
@Getter
@Setter
public class SysAuthUserVO {
    /**
     * 用户ID
     */
    private String id;

    /**
     * 部门ID
     */
    private Integer deptId;

    /**
     * token版本
     */
    private String tokenVersion;

    /**
     * 角色ID列表
     */
    private List<String> roleIdList;

    /**
     * 权限key列表
     */
    private List<String> permissions;
}
