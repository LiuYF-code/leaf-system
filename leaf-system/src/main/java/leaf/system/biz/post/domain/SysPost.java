package leaf.system.biz.post.domain;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;


/**
 * 系统-岗位模块 实体类
 *
 * @author LiuYF
 * @since 2026-12-21
 */
@Getter
@Setter
public class SysPost {
    /**
     * ID
     */
    private Integer id;

    /**
     * 岗位名称
     */
    private String postName;

    /**
     * 是否禁用
     */
    private String isDisable;

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 备注
     */
    private String memo;
}
