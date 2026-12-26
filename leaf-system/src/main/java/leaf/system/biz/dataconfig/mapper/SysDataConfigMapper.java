package leaf.system.biz.dataconfig.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import leaf.system.biz.dataconfig.domain.po.SysDataConfigPO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 系统-数据配置模块 Mapper
 *
 * @author LiuYF
 * @since 2026-09-10
 */
@Mapper
public interface SysDataConfigMapper extends BaseMapper<SysDataConfigPO> {
}
