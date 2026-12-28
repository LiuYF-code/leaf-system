package leaf.system.biz.menu.domain.vo;

import leaf.system.biz.menu.domain.SysMenu;
import leaf.system.biz.menu.domain.po.SysMenuPO;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.beans.BeanUtils;

import java.util.List;

/**
 * 系统-菜单模块 VO
 *
 * @author LiuYF
 * @since 2026-05-27
 */
@Getter
@Setter
@NoArgsConstructor
public class SysMenuVO extends SysMenu {
    public SysMenuVO(SysMenuPO po) {
        if (po != null) {
            BeanUtils.copyProperties(po, this);
        }
    }

    /**
     * 父级菜单名称
     */
    private String parentMenuName;

    /**
     * 创建人名称
     */
    private String createUserName;

    /**
     * 修改人名称
     */
    private String updateUserName;

    /**
     * 子菜单
     */
    private List<SysMenuVO> children;
}
