package leaf.system.biz.timedtask.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import leaf.system.biz.timedtask.domain.po.SysTimedTaskLogPO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 系统-定时任务日志模块 Mapper
 *
 * @author leaf admin
 * @since 2026-11-21
 */
@Mapper
public interface SysTimedTaskLogMapper extends BaseMapper<SysTimedTaskLogPO> {
}