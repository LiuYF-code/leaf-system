package leaf.system.biz.user.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import leaf.system.biz.user.domain.po.SysUserPO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 用户模块 Mapper
 *
 * @author LiuYF
 * @since 2026-06-01
 */
@Mapper
public interface SysUserMapper extends BaseMapper<SysUserPO> {
    Page<SysUserPO> getPage(
            Page<SysUserPO> page,
            @Param(Constants.WRAPPER) Wrapper<Object> wrapper
    );
}
