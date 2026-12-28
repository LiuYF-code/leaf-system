package leaf.system.biz.timedtask.domain.vo;

import leaf.system.biz.timedtask.domain.SysTimedTask;
import leaf.system.biz.timedtask.domain.po.SysTimedTaskPO;
import lombok.NoArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.BeanUtils;

/**
 * 系统-定时任务模块 VO
 *
 * @author LiuYF
 * @since 2026-11-21
 */
@Getter
@Setter
@NoArgsConstructor
public class SysTimedTaskVO extends SysTimedTask {
    public SysTimedTaskVO(SysTimedTaskPO po) {
        if (po != null) {
            BeanUtils.copyProperties(po, this);
        }
    }

    /**
     * 任务分组描述
     */
    private String taskGroupDesc;
}
