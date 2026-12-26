package leaf.system.biz.datadict.domain.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import leaf.system.biz.datadict.domain.SysDataDict;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 系统-数据字典模块 DTO
 *
 * @author LiuYF
 * @since 2026-11-29
 */
@Getter
@Setter
public class SysDataDictDTO extends SysDataDict {

    /**
     * 编码
     */
    @Size(max = 100)
    @NotEmpty
    private String code;

    /**
     * 名称
     */
    @Size(max = 200)
    @NotEmpty
    private String name;

    /**
     * 是否启用
     */
    @Size(max = 1)
    @NotEmpty
    private String isEnable;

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
