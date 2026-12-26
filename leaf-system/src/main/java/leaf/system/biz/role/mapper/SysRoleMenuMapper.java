package leaf.system.biz.role.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import leaf.system.biz.role.domain.po.SysRoleMenuPO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 角色菜单模块 Mapper
 *
 * @author LiuYF
 * @since 2026-06-02
 */
@Mapper
public interface SysRoleMenuMapper extends BaseMapper<SysRoleMenuPO> {
    /**
     * 通过角色和权限key查询数量(弃用)
     *
     * @param roleIdList 角色ID列表
     * @param permissionKey 权限key
     * @return 数量
     */
    @Deprecated
    int getCountByRoleAndPermissionKey(
            @Param("roleIdList") List<String> roleIdList,
            @Param("permissionKey") String permissionKey);
}
