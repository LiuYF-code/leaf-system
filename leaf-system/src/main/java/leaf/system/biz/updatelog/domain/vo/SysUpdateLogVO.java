package leaf.system.biz.updatelog.domain.vo;

import leaf.system.biz.updatelog.domain.SysUpdateLog;
import leaf.system.biz.updatelog.domain.po.SysUpdateLogPO;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.NoArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.BeanUtils;

import java.time.LocalDate;

/**
 * 系统-更新日志模块 VO
 *
 * @author LiuYF 
 * @since 2026-12-26
 */
@Getter
@Setter
@NoArgsConstructor
public class SysUpdateLogVO extends SysUpdateLog {
    public SysUpdateLogVO(SysUpdateLogPO po) {
        if (po != null) {
            BeanUtils.copyProperties(po, this);
        }
    }

    /**
     * 发布日期
     */
    @JsonFormat(pattern="yyyy-MM-dd")
    private LocalDate releaseDate;

    /**
     * 平台名称
     */
    private String platformName;
}
