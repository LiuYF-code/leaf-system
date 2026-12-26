package leaf.system.biz.role.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import leaf.system.biz.role.domain.po.SysRolePO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 角色模块 Mapper
 *
 * @author LiuYF
 * @since 2026-06-01
 */
@Mapper
public interface SysRoleMapper extends BaseMapper<SysRolePO> {
    /**
     * 根据用户ID查询角色列表
     *
     * @param userId 用户ID
     * @return List<SysRolePO>
     */
    @Select("""
        select a.role_id, a.role_name, a.is_allow_login_backend, a.is_disable, a.memo
        from sys_role a
        join sys_user_role b on a.role_id = b.role_id
        where
            a.ls_deleted = 0
            and b.user_id = #{userId}
    """)
    List<SysRolePO> listByUserId(String userId);
}
