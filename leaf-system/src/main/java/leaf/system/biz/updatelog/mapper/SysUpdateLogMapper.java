package leaf.system.biz.updatelog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import leaf.system.biz.updatelog.domain.po.SysUpdateLogPO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 系统-更新日志模块 Mapper
 *
 * @author LiuYF 
 * @since 2026-12-26
 */
@Mapper
public interface SysUpdateLogMapper extends BaseMapper<SysUpdateLogPO> {
}
