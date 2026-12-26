package leaf.system.biz.codegeneration.domain.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 系统-代码生成模块 下载 DTO
 *
 * @author LiuYF
 * @since 2026-08-25
 */
@Getter
@Setter
public class SysCodeGenerationDownloadDTO {
    /**
     * 表名
     */
    private List<GenCodeList> genCodeList;

    /**
     * 生成代码列表
     */
    @Getter
    @Setter
    public static class GenCodeList {
        /**
         * 路径
         */
        private String path;

        /**
         * 文件名称
         */
        private String filename;

        /**
         * 内容
         */
        private String content;
    }
}
