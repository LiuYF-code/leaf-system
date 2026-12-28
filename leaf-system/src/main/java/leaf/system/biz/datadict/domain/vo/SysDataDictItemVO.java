package leaf.system.biz.datadict.domain.vo;

import leaf.system.biz.datadict.domain.SysDataDictItem;
import leaf.system.biz.datadict.domain.po.SysDataDictItemPO;
import lombok.NoArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.BeanUtils;

/**
 * 系统-数据字典项模块 VO
 *
 * @author 超级棒棒糖
 * @since 2026-11-29
 */
@Getter
@Setter
@NoArgsConstructor
public class SysDataDictItemVO extends SysDataDictItem {
    public SysDataDictItemVO(SysDataDictItemPO po) {
        if (po != null) {
            BeanUtils.copyProperties(po, this);
        }
    }
}
