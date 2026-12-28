package leaf.system.biz.config.domain.vo;

import leaf.system.biz.config.domain.SysConfig;
import leaf.system.biz.config.domain.po.SysConfigPO;
import lombok.NoArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.BeanUtils;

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
        if (po != null) {
            BeanUtils.copyProperties(po, this);
        }
    }
}
