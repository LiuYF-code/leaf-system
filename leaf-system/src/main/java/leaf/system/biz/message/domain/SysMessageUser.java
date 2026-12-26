package leaf.system.biz.message.domain;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;


/**
 * 系统-消息-用户模块 实体类
 *
 * @author LiuYF
 * @since 2026-12-17
 */
@Getter
@Setter
public class SysMessageUser {
    /**
     * ID
     */
    private String id;

    /**
     * 消息ID
     */
    private Long messageId;

    /**
     * 用户ID
     */
    private Integer userId;

    /**
     * 浏览次数
     */
    private Integer readCount;

    /**
     * 浏览时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 是否删除
     */
    private String deleted;
}
