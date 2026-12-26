package leaf.system.biz.timedtask.domain.dto;

import leaf.system.biz.timedtask.domain.SysTimedTask;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 系统-定时任务模块 DTO
 *
 * @author LiuYF
 * @since 2026-11-21
 */
@Getter
@Setter
public class SysTimedTaskDTO extends SysTimedTask {

    /**
     * 最后执行时间
     */
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastExecuteTime;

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
