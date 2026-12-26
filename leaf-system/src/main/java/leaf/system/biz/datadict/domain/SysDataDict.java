package leaf.system.biz.datadict.domain;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;


/**
 * 系统-数据字典模块 实体类
 *
 * @author LiuYF
 * @since 2026-11-29
 */
@Getter
@Setter
public class SysDataDict {
    /**
     * ID
     */
    private String id;

    /**
     * 编码
     */
    private String code;

    /**
     * 名称
     */
    private String name;

    /**
     * 是否启用
     */
    private String isEnable;

    /**
     * 备注
     */
    private String memo;
}
