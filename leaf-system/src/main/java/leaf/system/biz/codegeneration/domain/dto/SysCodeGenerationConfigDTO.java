package leaf.system.biz.codegeneration.domain.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 系统-代码生成模块 配置 DTO
 *
 * @author LiuYF
 * @since 2026-12-08
 */
@Getter
@Setter
public class SysCodeGenerationConfigDTO {
    /**
     * 表名
     */
    private String tableName;

    /**
     * 内容
     */
    private String content;
}
