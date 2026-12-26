package leaf.system.biz.role.domain.po;

import com.baomidou.mybatisplus.annotation.*;
import leaf.system.biz.role.domain.SysRole;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 系统-角色模块 PO
 *
 * @author LiuYF
 * @since 2026-06-01
 */
@Getter
@Setter
@TableName("sys_role")
public class SysRolePO extends SysRole {
    /**
     * 声明主键字段
     */
    @TableId(value = "role_id", type = IdType.AUTO)
    private String id;

    // ========== 公共字段 ==========
    /**
     * 创建时间
     */
    @TableField("ls_create_time")
    private LocalDateTime lsCreateTime;

    /**
     * 创建人id
     */
    @TableField("ls_create_by")
    private String lsCreateBy;

    /**
     * 修改时间
     */
    @TableField("ls_update_time")
    private LocalDateTime lsUpdateTime;

    /**
     * 修改人id
     */
    @TableField("ls_update_by")
    private String lsUpdateBy;

    /**
     * 逻辑删除字段
     */
    @TableField("ls_deleted")
    @TableLogic(value = "0", delval = "1")  // 添加逻辑删除注解
    private String lsDeleted;

    /**
     * 版本字段
     */
    @TableField("ls_version")
    private Integer lsVersion;
}
