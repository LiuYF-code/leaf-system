package leaf.system.biz.timedtask.domain.po;

import com.baomidou.mybatisplus.annotation.*;
import leaf.system.biz.timedtask.domain.SysTimedTaskLog;
import lombok.Getter;
import lombok.Setter;

/**
 * 系统-定时任务日志模块 PO
 *
 * @author leaf admin
 * @since 2026-11-21
 */
@Getter
@Setter
@TableName("sys_timed_task_log")
public class SysTimedTaskLogPO extends SysTimedTaskLog {
    /**
     * ID
     */
    @TableId(value = "timed_task_log_id", type = IdType.AUTO)
    private String id;

    // ========== 公共字段 ==========
}
