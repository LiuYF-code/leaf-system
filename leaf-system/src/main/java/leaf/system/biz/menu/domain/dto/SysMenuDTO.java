package leaf.system.biz.menu.domain.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import leaf.system.biz.menu.domain.SysMenu;
import lombok.Getter;
import lombok.Setter;

/**
 * 系统-菜单模块 DTO
 *
 * @author LiuYF
 * @since 2026-05-27
 */
@Getter
@Setter
public class SysMenuDTO extends SysMenu {

    /**
     * 父级菜单ID
     */
    @Size(max = 11)
    private String parentMenuId;

    /**
     * 激活菜单项
     */
    @Size(max = 11)
    private String activeMenuId;

    /**
     * 菜单名称
     */
    @NotEmpty
    private String menuName;

    /**
     * 菜单图标
     */
    @Size(max = 100)
    private String icon;

    /**
     * url
     */
    @Size(max = 500)
    private String url;

    /**
     * 组件
     */
    @Size(max = 200)
    private String component;

    /**
     * 链接
     */
    @Size(max = 500)
    private String link;

    /**
     * 类型
     */
    @Pattern(regexp = "\\d", message = "只能为一位数字")
    private String type;

    /**
     * 权限标识
     */
    @Size(max = 200)
    private String permissionKey;

    /**
     * 是否显示
     */
    @Pattern(regexp = "[01]", message = "只能为0或1")
    private String isShow;

    /**
     * 备注
     */
    @Size(max = 500)
    private String memo;

    /**
     * 新排序
     */
    private String newSort;

    /**
     * 是否修改父级菜单
     */
    private Boolean isUpdateParent;

    // ========== 分页/排序属性 ==========
    /**
     * 页号
     */
    private String pageNum = "1";

    /**
     * 页大小
     */
    private String pageSize = "10";

    /**
     * 排序字段
     */
    private String sortColum;

    /**
     * 排序
     */
    private String sortOrder;
}
