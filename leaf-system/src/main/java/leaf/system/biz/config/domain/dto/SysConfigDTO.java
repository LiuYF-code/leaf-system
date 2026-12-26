package leaf.system.biz.config.domain.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import leaf.system.biz.config.domain.SysConfig;
import lombok.Getter;
import lombok.Setter;

/**
 * 系统-配置模块 DTO
 *
 * @author LiuYF
 * @since 2026-11-18
 */
@Getter
@Setter
public class SysConfigDTO extends SysConfig {

    /**
     * 配置键
     */
    @Size(max = 50)
    @NotEmpty
    private String configKey;

    /**
     * 配置值
     */
    @Size(max = 5000)
    private String configValue;

    /**
     * 配置描述
     */
    @Size(max = 300)
    private String configDesc;

    /**
     * 配置类型
     */
    @Pattern(regexp = "\\d")
    @NotEmpty
    private String configType;

    /**
     * 访问等级
     */
    @Pattern(regexp = "\\d")
    @NotEmpty
    private String accessLevel;

    /**
     * 备注
     */
    @Size(max = 500)
    private String memo;

    // ========== 分页/排序属性 ==========
    /**
     * 页号
     */
    private Integer pageNum = 1;

    /**
     * 页大小
     */
    private Integer pageSize = 10;

    /**
     * 排序字段
     */
    private String sortColum;

    /**
     * 排序
     */
    private String sortOrder;
}
