package leaf.system.biz.menu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import leaf.system.biz.menu.domain.po.SysMenuPO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 系统-菜单模块 Mapper
 *
 * @author LiuYF
 * @since 2026-05-27
 */
@Mapper
public interface SysMenuMapper extends BaseMapper<SysMenuPO> {
    /**
     * 通过角色获取菜单列表
     *
     * @param roleIdList 角色ID列表
     * @param type 菜单类型列表
     * @return List<SysMenuPO>
     */
    List<SysMenuPO> getByRole(
            @Param("roleIdList") List<String> roleIdList,
            @Param("type") List<String> type);

    /**
     * 通过角色获取权限key列表
     *
     * @param roleIdList 角色ID列表
     * @return 权限key列表
     */
    List<String> getPermissionKeyListByRole(@Param("roleIdList") List<String> roleIdList);

    /**
     * 获取最大排序
     *
     * @return 最大排序
     */
    @Select("select max(sort) from sys_menu")
    int getMaxSort();

    @Update("""
        update sys_menu
        set sort = sort - 1
        where sort > #{sort}
            and sort <= #{newSort}
    """)
    int updateSortReduce(int sort, int newSort);

    @Update("""
        update sys_menu
        set sort = sort + 1
        where sort < #{sort}
            and sort >= #{newSort}
    """)
    int updateSortAdd(int sort, int newSort);
}
