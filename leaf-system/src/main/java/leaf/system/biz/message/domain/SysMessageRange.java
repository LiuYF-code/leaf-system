package leaf.system.biz.message.domain;

import lombok.Getter;
import lombok.Setter;

/**
 * 系统-消息-范围模块 实体类
 *
 * @author 超级棒棒糖
 * @since 2026-12-10
 */
@Getter
@Setter
public class SysMessageRange {
    /**
     * ID
     */
    private String id;

    /**
     * 消息ID
     */
    private Long messageId;

    /**
     * 接收ID
     */
    private String receiveId;

    /**
     * 接收类型
     */
    private String receiveType;
}
