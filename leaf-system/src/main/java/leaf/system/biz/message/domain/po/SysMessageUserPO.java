package leaf.system.biz.message.domain.po;

import com.baomidou.mybatisplus.annotation.*;
import leaf.system.biz.message.domain.SysMessageUser;
import lombok.Getter;
import lombok.Setter;

/**
 * 系统-消息-用户模块 PO
 *
 * @author LiuYF
 * @since 2026-12-17
 */
@Getter
@Setter
@TableName("sys_message_user")
public class SysMessageUserPO extends SysMessageUser {
    /**
     * ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private String id;

    // ========== 公共字段 ==========
}
