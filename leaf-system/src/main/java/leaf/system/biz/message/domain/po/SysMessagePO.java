package leaf.system.biz.message.domain.po;

import com.baomidou.mybatisplus.annotation.*;
import leaf.system.biz.message.domain.SysMessage;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 系统-消息模块 PO
 *
 * @author LiuYF
 * @since 2026-12-08
 */
@Getter
@Setter
@TableName("sys_message")
public class SysMessagePO extends SysMessage {
    /**
     * ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户浏览次数
     */
    private Integer userReadCount;

    // ========== 公共字段 ==========

    /**
     * 创建时间
     */
    @TableField(value = "ls_create_time", fill = FieldFill.INSERT)
    private LocalDateTime lsCreateTime;

    /**
     * 创建者
     */
    @TableField(value = "ls_create_by", fill = FieldFill.INSERT)
    private String lsCreateBy;

    /**
     * 更新时间
     */
    @TableField(value = "ls_update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime lsUpdateTime;

    /**
     * 更新者
     */
    @TableField(value = "ls_update_by", fill = FieldFill.INSERT_UPDATE)
    private String lsUpdateBy;

    /**
     * 逻辑删除
     */
    @TableField("ls_deleted")
    @TableLogic(value = "0", delval = "1")  // 添加逻辑删除注解
    private String lsDeleted;

    /**
     * 版本号
     */
    @TableField("ls_version")
    private String lsVersion;
}
