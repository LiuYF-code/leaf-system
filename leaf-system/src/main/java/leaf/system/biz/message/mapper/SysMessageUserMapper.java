package leaf.system.biz.message.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import leaf.system.biz.message.domain.po.SysMessageUserPO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 系统-消息-用户模块 Mapper
 *
 * @author LiuYF
 * @since 2026-12-17
 */
@Mapper
public interface SysMessageUserMapper extends BaseMapper<SysMessageUserPO> {
}
