package leaf.system.biz.datadict.domain;

import lombok.Getter;
import lombok.Setter;

/**
 * 系统-数据字典项模块 实体类
 *
 * @author LiuYF
 * @since 2026-11-29
 */
@Getter
@Setter
public class SysDataDictItem {
    /**
     * ID
     */
    private String id;

    /**
     * 字典ID
     */
    private Integer dictId;

    /**
     * 名称
     */
    private String name;

    /**
     * 值
     */
    private String value;

    /**
     * 是否启用
     */
    private String isEnable;

    /**
     * 扩展属性
     */
    private String expansion;

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 备注
     */
    private String memo;
}
