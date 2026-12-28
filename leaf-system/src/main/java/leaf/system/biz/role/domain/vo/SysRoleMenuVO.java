package leaf.system.biz.role.domain.vo;

import leaf.system.biz.role.domain.SysRoleMenu;
import leaf.system.biz.role.domain.po.SysRoleMenuPO;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.beans.BeanUtils;

/**
 * 系统-角色-菜单模块 VO
 *
 * @author LiuYF
 * @since 2026-09-18
 */
@Getter
@Setter
@NoArgsConstructor
public class SysRoleMenuVO extends SysRoleMenu {
    public SysRoleMenuVO(SysRoleMenuPO po) {
        if (po != null) {
            BeanUtils.copyProperties(po, this);
        }
    }
}
