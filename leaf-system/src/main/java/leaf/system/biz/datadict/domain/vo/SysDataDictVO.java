package leaf.system.biz.datadict.domain.vo;

import leaf.system.biz.datadict.domain.SysDataDict;
import leaf.system.biz.datadict.domain.po.SysDataDictPO;
import lombok.NoArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.BeanUtils;

/**
 * 系统-数据字典模块 VO
 *
 * @author LiuYF
 * @since 2026-11-29
 */
@Getter
@Setter
@NoArgsConstructor
public class SysDataDictVO extends SysDataDict {
    public SysDataDictVO(SysDataDictPO po) {
        if (po != null) {
            BeanUtils.copyProperties(po, this);
        }
    }
}
