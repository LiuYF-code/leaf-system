package leaf.system.biz.timedtask.domain;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;


/**
 * 系统-定时任务日志模块 实体类
 *
 * @author leaf admin
 * @since 2026-11-21
 */
@Getter
@Setter
public class SysTimedTaskLog {
    /**
     * ID
     */
    private String id;

    /**
     * 定时任务ID
     */
    private String timedTaskId;

    /**
     * 方法路径
     */
    private String methodPath;

    /**
     * 开始时间
     */
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    private LocalDateTime endTime;

    /**
     * 耗时
     */
    private Long time;

    /**
     * 状态
     */
    private String status;

    /**
     * 类型
     */
    private String type;

    /**
     * 结果
     */
    private String result;
}
