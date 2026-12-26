package leaf.system.biz.message.domain;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;


/**
 * 系统-消息模块 实体类
 *
 * @author LiuYF
 * @since 2026-12-08
 */
@Getter
@Setter
public class SysMessage {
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
     * 发送人ID
     */
    private Integer senderId;

    /**
     * 发送时间
     */
    private LocalDateTime sendTime;

    /**
     * 状态
     */
    private String status;

    /**
     * 可见范围
     */
    private String visibleRange;

    /**
     * 浏览次数
     */
    private Integer readCount;
}
