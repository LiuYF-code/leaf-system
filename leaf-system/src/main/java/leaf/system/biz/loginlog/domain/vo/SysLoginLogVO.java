package leaf.system.biz.loginlog.domain.vo;

import leaf.system.biz.loginlog.domain.SysLoginLog;
import leaf.system.biz.loginlog.domain.po.SysLoginLogPO;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.NoArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.BeanUtils;

import java.time.LocalDateTime;

/**
 * 系统-登录日志模块 VO
 *
 * @author LiuYF
 * @since 2026-12-28
 */
@Getter
@Setter
@NoArgsConstructor
public class SysLoginLogVO extends SysLoginLog {
    public SysLoginLogVO(SysLoginLogPO po) {
        if (po != null) {
            BeanUtils.copyProperties(po, this);
        }
    }

    /**
     * 登录时间
     */
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
    private LocalDateTime loginTime;

    /**
     * 用户名称
     */
    private String userName;
}
