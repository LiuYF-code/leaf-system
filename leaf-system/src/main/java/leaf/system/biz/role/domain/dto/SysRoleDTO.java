package leaf.system.biz.role.domain.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import leaf.system.biz.role.domain.SysRole;
import lombok.Getter;
import lombok.Setter;

/**
 * 系统-角色模块 DTO
 *
 * @author LiuYF
 * @since 2026-09-16
 */
@Getter
@Setter
public class SysRoleDTO extends SysRole {
    /**
     * 角色名称
     */
    @Size(max = 50)
    @NotEmpty
    private String roleName;

    /**
     * 数据范围
     */
    @Pattern(regexp = "[1234]")
    @NotEmpty
    private String dataScope;

    /**
     * 是否允许登录后台
     */
    @Pattern(regexp = "[01]")
    @NotEmpty
    private String isAllowLoginBackend;

    /**
     * 是否禁用
     */
    @Pattern(regexp = "[01]")
    @NotEmpty
    private String isDisable;

    /**
     * 备注
     */
    @Size(max = 500)
    private String memo;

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
