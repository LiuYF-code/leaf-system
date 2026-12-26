package leaf.system.biz.menu.domain.po;

import com.baomidou.mybatisplus.annotation.*;
import leaf.system.biz.menu.domain.SysMenu;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 系统-菜单模块 PO
 *
 * @author LiuYF
 * @since 2026-05-27
 */
@Getter
@Setter
@TableName("sys_menu")
public class SysMenuPO extends SysMenu {
    /**
     * 声明主键字段
     */
    @TableId(value = "menu_id", type = IdType.AUTO)
    private String id;

    // ========== 公共字段 ==========

    /**
     * 创建时间
     */
    @TableField(value = "ls_create_time", fill = FieldFill.INSERT)
    private LocalDateTime lsCreateTime;

    /**
     * 创建人id
     */
    @TableField(value = "ls_create_by", fill = FieldFill.INSERT)
    private String lsCreateBy;

    /**
     * 修改时间
     */
    @TableField(value = "ls_update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime lsUpdateTime;

    /**
     * 修改人id
     */
    @TableField(value = "ls_update_by", fill = FieldFill.INSERT_UPDATE)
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
