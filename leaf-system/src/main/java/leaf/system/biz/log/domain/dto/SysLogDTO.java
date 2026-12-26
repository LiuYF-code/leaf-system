package leaf.system.biz.log.domain.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * 系统-日志模块 DTO
 *
 * @author LiuYF
 * @since 2026-10-30
 */
@Getter
@Setter
public class SysLogDTO {
    /**
     * 名称
     */
    private String name;

    /**
     * 路径
     */
    private String path;
}
