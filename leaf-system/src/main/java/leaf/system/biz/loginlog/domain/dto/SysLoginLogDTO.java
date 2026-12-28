package leaf.system.biz.loginlog.domain.dto;

import leaf.system.biz.loginlog.domain.SysLoginLog;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

/**
 * 系统-登录日志模块 DTO
 *
 * @author LiuYF
 * @since 2026-12-28
 */
@Getter
@Setter
public class SysLoginLogDTO extends SysLoginLog {
    /**
     * 登录时间起始
     */
    private LocalDate loginTimeStart;

    /**
     * 登录时间结束
     */
    private LocalDate loginTimeEnd;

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
