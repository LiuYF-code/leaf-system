package leaf.system.biz.message.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 系统-消息模块 我的消息 VO
 *
 * @author LiuYF
 * @since 2026-12-18
 */
@Getter
@Setter
public class SysMessageMyMessageVO {
    /**
     * ID
     */
    private Long id;

    /**
     * 标题
     */
    private String title;

    /**
     * 内容
     */
    private String content;

    /**
     * 类型
     */
    private String type;

    /**
     * 类型
     */
    private String typeName;

    /**
     * 发送人ID
     */
    private Integer senderId;

    /**
     * 发送人ID
     */
    private String senderName;

    /**
     * 发送时间
     */
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
    private LocalDateTime sendTime;

    /**
     * 浏览次数
     */
    private Integer readCount;

    /**
     * 用户浏览次数
     */
    private Integer userReadCount;
}
