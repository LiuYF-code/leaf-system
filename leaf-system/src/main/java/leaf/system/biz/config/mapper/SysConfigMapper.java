package leaf.system.biz.config.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import leaf.system.biz.config.domain.po.SysConfigPO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 系统-配置模块 Mapper
 *
 * @author LiuYF
 * @since 2026-07-04
 */
@Mapper
public interface SysConfigMapper extends BaseMapper<SysConfigPO> {
}
