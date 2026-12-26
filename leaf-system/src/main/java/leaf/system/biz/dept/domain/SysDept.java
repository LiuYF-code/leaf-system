package leaf.system.biz.dept.domain;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;


/**
 * 系统-部门模块 实体类
 *
 * @author LiuYF
 * @since 2026-12-22
 */
@Getter
@Setter
public class SysDept {
    /**
     * ID
     */
    private String id;

    /**
     * 父ID
     */
    private String parentId;

    /**
     * ID路径
     */
    private String idPath;

    /**
     * 部门名称
     */
    private String deptName;

    /**
     * 负责人ID
     */
    private String managerId;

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
