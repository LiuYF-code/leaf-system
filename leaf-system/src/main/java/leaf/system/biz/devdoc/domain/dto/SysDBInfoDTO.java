package leaf.system.biz.devdoc.domain.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * 系统-开发文档模块 数据库信息 DTO
 *
 * @author LiuYF
 * @since 2026-07-09
 */
@Getter
@Setter
@Builder
public class SysDBInfoDTO {
    /**
     * 表名
     */
    private String tableName;

    /**
     * 表注释
     */
    private String tableComment;

    // ========== 分页/排序属性 ==========
    /**
     * 排序字段
     */
    private String sortColum;

    /**
     * 排序
     */
    private String sortOrder;
}
