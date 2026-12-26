package leaf.system.biz.updatelog.domain.po;

import com.baomidou.mybatisplus.annotation.*;
import leaf.system.biz.updatelog.domain.SysUpdateLog;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 系统-更新日志模块 PO
 *
 * @author LiuYF 
 * @since 2026-12-26
 */
@Getter
@Setter
@TableName("sys_update_log")
public class SysUpdateLogPO extends SysUpdateLog {
    /**
     * ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private String id;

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
