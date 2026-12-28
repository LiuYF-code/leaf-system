package leaf.system.biz.loginlog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import leaf.system.biz.loginlog.domain.po.SysLoginLogPO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 系统-登录日志模块 Mapper
 *
 * @author LiuYF
 * @since 2026-12-28
 */
@Mapper
public interface SysLoginLogMapper extends BaseMapper<SysLoginLogPO> {
}
