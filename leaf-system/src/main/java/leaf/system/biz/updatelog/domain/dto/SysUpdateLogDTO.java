package leaf.system.biz.updatelog.domain.dto;

import leaf.system.biz.updatelog.domain.SysUpdateLog;
import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

/**
 * 系统-更新日志模块 DTO
 *
 * @author LiuYF 
 * @since 2026-12-26
 */
@Getter
@Setter
public class SysUpdateLogDTO extends SysUpdateLog {

    /**
     * 平台
     */
    @Size(max = 50)
    @NotEmpty
    private String platform;

    /**
     * 版本号
     */
    @Size(max = 50)
    @NotEmpty
    private String version;

    /**
     * 类型
     */
    @Pattern(regexp = "[1234]")
    @NotEmpty
    private String type;

    /**
     * 发布日期
     */
    @JsonFormat(pattern="yyyy-MM-dd")
    private LocalDate releaseDate;

    /**
     * 是否发布
     */
    @Size(max = 1)
    @NotEmpty
    private String isReleased;

    /**
     * 是否强制更新
     */
    @Size(max = 1)
    @NotEmpty
    private String isForce;

    /**
     * 最低兼容版本
     */
    @Size(max = 255)
    private String minVersion;

    /**
     * url
     */
    @Size(max = 300)
    private String url;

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
