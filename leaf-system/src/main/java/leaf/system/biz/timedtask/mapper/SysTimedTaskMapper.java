package leaf.system.biz.timedtask.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import leaf.system.biz.timedtask.domain.po.SysTimedTaskPO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 系统-定时任务模块 Mapper
 *
 * @author LiuYF
 * @since 2026-11-21
 */
@Mapper
public interface SysTimedTaskMapper extends BaseMapper<SysTimedTaskPO> {
}
