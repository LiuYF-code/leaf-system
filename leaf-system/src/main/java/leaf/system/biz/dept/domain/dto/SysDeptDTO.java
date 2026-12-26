package leaf.system.biz.dept.domain.dto;

import leaf.system.biz.dept.domain.SysDept;
import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 系统-部门模块 DTO
 *
 * @author LiuYF
 * @since 2026-12-22
 */
@Getter
@Setter
public class SysDeptDTO extends SysDept {

    /**
     * 部门名称
     */
    @Size(max = 50)
    @NotEmpty
    private String deptName;

    /**
     * 是否禁用
     */
    @Size(max = 1)
    @NotEmpty
    private String isDisable;

    /**
     * 备注
     */
    @Size(max = 500)
    private String memo;

    /**
     * 是否启用
     */
    private Boolean enabled = false;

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
