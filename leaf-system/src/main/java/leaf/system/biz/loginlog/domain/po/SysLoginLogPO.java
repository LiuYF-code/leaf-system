package leaf.system.biz.loginlog.domain.po;

import com.baomidou.mybatisplus.annotation.*;
import leaf.system.biz.loginlog.domain.SysLoginLog;
import lombok.Getter;
import lombok.Setter;

/**
 * 系统-登录日志模块 PO
 *
 * @author LiuYF
 * @since 2026-12-28
 */
@Getter
@Setter
@TableName("sys_login_log")
public class SysLoginLogPO extends SysLoginLog {
    /**
     * ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private String id;

    // ========== 公共字段 ==========
}
