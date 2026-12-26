package leaf.system.biz.timedtask.domain.dto;

import leaf.system.biz.timedtask.domain.SysTimedTaskLog;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 系统-定时任务日志模块 DTO
 *
 * @author LiuYF
 * @since 2026-11-24
 */
@Getter
@Setter
public class SysTimedTaskLogDTO extends SysTimedTaskLog {

    /**
     * 开始时间
     */
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    /**
     * 开始时间开始
     */
    @JsonFormat(pattern="yyyy-MM-dd")
    private LocalDate startTimeStart;

    /**
     * 开始时间结束
     */
    @JsonFormat(pattern="yyyy-MM-dd")
    private LocalDate startTimeEnd;

    /**
     * 结束时间
     */
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    /**
     * 结束时间开始
     */
    @JsonFormat(pattern="yyyy-MM-dd")
    private LocalDate endTimeStart;

    /**
     * 结束时间结束
     */
    @JsonFormat(pattern="yyyy-MM-dd")
    private LocalDate endTimeEnd;

    // ========== 分页/排序属性 ==========
    /**
     * 页号
     */
    private Integer pageNum = 1;

    /**
     * 页大小
     */
    private Integer pageSize = 10;

    /**
     * 排序字段
     */
    private String sortColum;

    /**
     * 排序
     */
    private String sortOrder;
}
