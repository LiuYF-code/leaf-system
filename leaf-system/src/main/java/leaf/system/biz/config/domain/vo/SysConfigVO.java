package leaf.system.biz.config.domain.vo;

import leaf.system.biz.config.domain.SysConfig;
import leaf.system.biz.config.domain.po.SysConfigPO;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.NoArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.BeanUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 系统-配置模块 VO
 *
 * @author LiuYF
 * @since 2026-11-18
 */
@Getter
@Setter
@NoArgsConstructor
public class SysConfigVO extends SysConfig {
    public SysConfigVO(SysConfigPO po) {
        BeanUtils.copyProperties(po, this);
    }
}
