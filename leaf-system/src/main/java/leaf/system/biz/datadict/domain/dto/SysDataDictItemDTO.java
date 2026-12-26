package leaf.system.biz.datadict.domain.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import leaf.system.biz.datadict.domain.SysDataDictItem;
import lombok.Getter;
import lombok.Setter;

/**
 * 系统-数据字典项模块 DTO
 *
 * @author LiuYF
 * @since 2026-11-29
 */
@Getter
@Setter
public class SysDataDictItemDTO extends SysDataDictItem {

    /**
     * 字典ID
     */
    @NotNull
    private Integer dictId;

    /**
     * 名称
     */
    @Size(max = 200)
    @NotEmpty
    private String name;

    /**
     * 值
     */
    @Size(max = 200)
    private String value;

    /**
     * 是否启用
     */
    @Size(max = 1)
    @NotEmpty
    private String isEnable;

    /**
     * 扩展属性
     */
    @Size(max = 500)
    private String expansion;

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
