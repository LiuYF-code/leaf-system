package leaf.system.biz.codegeneration.domain.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 系统-代码生成模块 生成代码 DTO
 *
 * @author LiuYF
 * @since 2026-07-09
 */
@Getter
@Setter
public class SysCodeGenerationGenCodeDTO {
    /**
     * 表名
     */
    private String tableName;

    /**
     * 表注释
     */
    private String tableComment;

    /**
     * 包名
     */
    private String packageName;

    /**
     * 类名
     */
    private String className;

    /**
     * 接口根地址
     */
    private String apiRootPath;

    /**
     * 主键
     */
    private String primaryKey;

    /**
     * 组件地址
     */
    private String componentPath;

    /**
     * api地址
     */
    private String apiPath;

    /**
     * 作者
     */
    private String author;

    /**
     * 字段列表
     */
    private List<ColumnList> columnList;

    @Getter
    @Setter
    public static class ColumnList {
        /**
         * 字段类型
         */
        private String columnType;

        /**
         * 字段名
         */
        private String columnName;

        /**
         * 字段标题
         */
        private String title;

        /**
         * 查询
         */
        private Boolean search = false;

        /**
         * 排序
         */
        private Boolean sort = false;

        /**
         * 非空
         */
        private Boolean notNull = false;

        /**
         * 编辑
         */
        private Boolean edit = false;

        /**
         * 公共字段
         */
        private Boolean publicField = false;

        /**
         * 显示
         */
        private Boolean visible = false;

        /**
         * 对齐
         */
        private String align;

        /**
         * 控件类型
         */
        private Integer controlType = 1;

        /**
         * 宽度
         */
        private Integer width = 100;
    }
}
