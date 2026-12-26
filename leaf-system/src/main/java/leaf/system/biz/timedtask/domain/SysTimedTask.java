package leaf.system.biz.timedtask.domain;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;


/**
 * 系统-定时任务模块 实体类
 *
 * @author LiuYF
 * @since 2026-11-21
 */
@Getter
@Setter
public class SysTimedTask {
    /**
     * ID
     */
    private String id;

    /**
     * 任务名称
     */
    private String name;

    /**
     * 任务分组
     */
    private String taskGroup;

    /**
     * 方法路径
     */
    private String methodPath;

    /**
     * Cron表达式
     */
    private String cronExpression;

    /**
     * 状态
     */
    private String status;

    /**
     * 故障策略
     */
    private String misfirePolicy;

    /**
     * 并发执行
     */
    private String concurrentExecute;

    /**
     * 是否记录日志
     */
    private String isLog;

    /**
     * 备注
     */
    private String memo;
}
