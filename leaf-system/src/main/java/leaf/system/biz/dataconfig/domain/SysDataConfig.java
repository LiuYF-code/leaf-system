package leaf.system.biz.dataconfig.domain;

import lombok.Getter;
import lombok.Setter;

/**
 * 系统-数据配置模块 实体类
 *
 * @author LiuYF
 * @since 2026-09-09
 */
@Getter
@Setter
public class SysDataConfig {
    /**
     * ID
     */
    private String id;

    /**
     * 键
     */
    private String configKey;

    /**
     * 配置值
     */
    private String value;

    /**
     * 备注
     */
    private String memo;
}

