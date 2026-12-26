package leaf.system.biz.menu.domain;

import lombok.Getter;
import lombok.Setter;

/**
 * 系统-菜单模块 实体类
 *
 * @author LiuYF
 * @since 2026-05-27
 */
@Getter
@Setter
public class SysMenu {
    /**
     * ID
     */
    private String id;

    /**
     * 父级菜单ID
     */
    private String parentMenuId;

    /**
     * 激活菜单ID
     */
    private String activeMenuId;

    /**
     * 菜单名称
     */
    private String menuName;

    /**
     * 图标
     */
    private String icon;

    /**
     * url
     */
    private String url;

    /**
     * 组件
     */
    private String component;

    /**
     * 链接
     */
    private String link;

    /**
     * 类型
     */
    private String type;

    /**
     * 权限标识
     */
    private String permissionKey;

    /**
     * 是否显示
     */
    private String isShow;

    /**
     * 开启页面缓存
     */
    private String pageCachable;

    /**
     * 排序
     */
    private String sort;

    /**
     * 备注
     */
    private String memo;
}
