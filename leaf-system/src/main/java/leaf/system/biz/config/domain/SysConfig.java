package leaf.system.biz.config.domain;

import lombok.Getter;
import lombok.Setter;

/**
 * 系统-配置模块 实体类
 *
 * @author LiuYF
 * @since 2026-07-01
 */
@Getter
@Setter
public class SysConfig {
    /**
     * ID
     */
    private String id;

    /**
     * 配置键
     */
    private String configKey;

    /**
     * 配置值
     */
    private String configValue;

    /**
     * 配置描述
     */
    private String configDesc;

    /**
     * 配置类型  1:文本 2:图片路径 3:文件路径
     */
    private String configType;

    /**
     * 访问等级
     */
    private String accessLevel;

    /**
     * 备注
     */
    private String memo;
}
