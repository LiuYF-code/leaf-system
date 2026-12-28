package leaf.system.biz.dataconfig.domain.vo;

import leaf.system.biz.dataconfig.domain.SysDataConfig;
import leaf.system.biz.dataconfig.domain.po.SysDataConfigPO;
import lombok.NoArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.BeanUtils;

/**
 * 系统-数据配置模块 VO
 *
 * @author LiuYF
 * @since 2026-09-10
 */
@Getter
@Setter
@NoArgsConstructor
public class SysDataConfigVO extends SysDataConfig {
    public SysDataConfigVO(SysDataConfigPO po) {
        if (po != null) {
            BeanUtils.copyProperties(po, this);
        }
    }
}
