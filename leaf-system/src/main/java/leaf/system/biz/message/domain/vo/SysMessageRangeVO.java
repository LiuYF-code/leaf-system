package leaf.system.biz.message.domain.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import leaf.system.biz.message.domain.SysMessageRange;
import leaf.system.biz.message.domain.po.SysMessageRangePO;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.beans.BeanUtils;

/**
 * 系统-消息-范围模块 VO
 *
 * @author LiuYF
 * @since 2026-12-24
 */
@Getter
@Setter
@NoArgsConstructor
public class SysMessageRangeVO extends SysMessageRange {
    public SysMessageRangeVO(SysMessageRangePO po) {
        if (po != null) {
            BeanUtils.copyProperties(po, this);
        }
    }

    /**
     * 接收者名称
     */
    @TableField(exist = false)
    private String receiveName;
}
