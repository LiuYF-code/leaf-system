package leaf.system.biz.log.domain.vo;

import lombok.*;

import java.util.List;

/**
 * 系统-日志模块 VO
 *
 * @author LiuYF
 * @since 2026-09-20
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SysLogVO {
    /**
     * 类型
     */
    private String type;

    /**
     * 名称
     */
    private String name;

    /**
     * 路径
     */
    private String path;

    /**
     * 更新时间
     */
    private String updateTime;

    /**
     * 子节点
     */
    private List<SysLogVO> children;
}
