package leaf.system.biz.message.domain.po;

import com.baomidou.mybatisplus.annotation.*;
import leaf.system.biz.message.domain.SysMessageRange;
import lombok.Getter;
import lombok.Setter;

/**
 * 系统-消息-范围模块 PO
 *
 * @author LiuYF
 * @since 2026-12-10
 */
@Getter
@Setter
@TableName("sys_message_range")
public class SysMessageRangePO extends SysMessageRange {
    /**
     * ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private String id;

    /**
     * 接收者名称
     */
    @TableField(exist = false)
    private String receiveName;
}
