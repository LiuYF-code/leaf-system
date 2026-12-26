package leaf.system.biz.updatelog.domain;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;


/**
 * 系统-更新日志模块 实体类
 *
 * @author LiuYF 
 * @since 2026-12-26
 */
@Getter
@Setter
public class SysUpdateLog {
    /**
     * ID
     */
    private String id;

    /**
     * 平台
     */
    private String platform;

    /**
     * 版本号
     */
    private String version;

    /**
     * 内容
     */
    private String content;

    /**
     * 类型
     */
    private String type;

    /**
     * 发布日期
     */
    private LocalDate releaseDate;

    /**
     * 是否发布
     */
    private String isReleased;

    /**
     * 是否强制更新
     */
    private String isForce;

    /**
     * 最低兼容版本
     */
    private String minVersion;

    /**
     * url
     */
    private String url;

    /**
     * 备注
     */
    private String memo;
}
