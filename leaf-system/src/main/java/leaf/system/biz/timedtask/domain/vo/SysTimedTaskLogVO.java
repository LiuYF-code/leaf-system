package leaf.system.biz.timedtask.domain.vo;

import leaf.system.biz.timedtask.domain.SysTimedTaskLog;
import leaf.system.biz.timedtask.domain.po.SysTimedTaskLogPO;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.NoArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.BeanUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 系统-定时任务日志模块 VO
 *
 * @author LiuYF
 * @since 2026-11-24
 */
@Getter
@Setter
@NoArgsConstructor
public class SysTimedTaskLogVO extends SysTimedTaskLog {
    public SysTimedTaskLogVO(SysTimedTaskLogPO po) {
        BeanUtils.copyProperties(po, this);
    }

    /**
     * 开始时间
     */
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;
}
