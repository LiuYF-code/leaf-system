package leaf.system.biz.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import leaf.system.biz.user.domain.po.SysUserRolePO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SysUserRoleMapper extends BaseMapper<SysUserRolePO> {
    /**
     * 批量新增
     *
     * @param batchList List<SysUserRolePO>
     * @return int
     */
    int batchAdd(@Param("list") List<SysUserRolePO> batchList);

    /**
     * 通过用户获取角色ID列表
     *
     * @param userIdList 用户ID列表
     * @param onlyBackend 是否只查询后端角色
     * @return 角色ID列表
     */
    List<String> getRoleIdListByUser(@Param("list") List<String> userIdList,
                                     @Param("onlyBackend") boolean onlyBackend);
}
