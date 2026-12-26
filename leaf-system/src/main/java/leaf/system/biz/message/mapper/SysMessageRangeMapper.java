package leaf.system.biz.message.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import leaf.system.biz.message.domain.po.SysMessageRangePO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 系统-消息-范围模块 Mapper
 *
 * @author LiuYF
 * @since 2026-12-10
 */
@Mapper
public interface SysMessageRangeMapper extends BaseMapper<SysMessageRangePO> {
    List<SysMessageRangePO> getListByMessageId(String messageId);
}
