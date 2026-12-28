package leaf.system.biz.user.domain.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import leaf.system.biz.role.domain.vo.SysRoleVO;
import leaf.system.biz.user.domain.SysUser;
import leaf.system.biz.user.domain.po.SysUserPO;
import lombok.NoArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.BeanUtils;

import java.util.List;

/**
 * 系统-用户模块 VO
 *
 * @author LiuYF
 * @since 2026-06-01
 */
@Getter
@Setter
@NoArgsConstructor
public class SysUserVO extends SysUser {
    public SysUserVO(SysUserPO po) {
        if (po != null) {
            BeanUtils.copyProperties(po, this);
        }
    }

    /**
     * 角色
     */
    private String role;

    /**
     * 角色ID列表
     */
    private List<String> roleIdList;

    /**
     * 权限key列表
     */
    private List<String> permissions;

    /**
     * 角色列表
     */
    private List<SysRoleVO> roleList;

    /**
     * 部门
     */
    private String dept;

    /**
     * 岗位
     */
    private String post;

    // ========== 忽略属性 ==========
    /**
     * 密码
     */
    @JsonIgnore
    private String password;
}
