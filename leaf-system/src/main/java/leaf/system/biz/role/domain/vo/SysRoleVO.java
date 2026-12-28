package leaf.system.biz.role.domain.vo;

import leaf.system.biz.role.domain.SysRole;
import leaf.system.biz.role.domain.po.SysRolePO;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.beans.BeanUtils;

/**
 * 系统-角色模块 VO
 *
 * @author LiuYF
 * @since 2026-06-01
 */
@Getter
@Setter
@NoArgsConstructor
public class SysRoleVO extends SysRole {
    public SysRoleVO(SysRolePO po) {
        if (po != null) {
            BeanUtils.copyProperties(po, this);
        }
    }
}
