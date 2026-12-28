package leaf.system.biz.message.domain.vo;

import leaf.system.biz.message.domain.SysMessage;
import leaf.system.biz.message.domain.po.SysMessagePO;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.NoArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.BeanUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 系统-消息模块 VO
 *
 * @author LiuYF
 * @since 2026-12-08
 */
@Getter
@Setter
@NoArgsConstructor
public class SysMessageVO extends SysMessage {
    public SysMessageVO(SysMessagePO po) {
        if (po != null) {
            BeanUtils.copyProperties(po, this);
        }
    }

    /**
     * 发送时间
     */
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
    private LocalDateTime sendTime;

    /**
     * 接收范围分组
     */
    private Map<String, List<SysMessageRangeVO>> rangeByType;

    /**
     * 类型
     */
    private String typeName;

    /**
     * 发送人ID
     */
    private String senderName;
}
