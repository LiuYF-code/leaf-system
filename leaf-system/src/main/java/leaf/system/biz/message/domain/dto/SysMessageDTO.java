package leaf.system.biz.message.domain.dto;

import leaf.system.biz.message.domain.SysMessage;
import jakarta.validation.constraints.*;
import leaf.system.biz.message.domain.vo.SysMessageRangeVO;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 系统-消息模块 DTO
 *
 * @author LiuYF
 * @since 2026-12-08
 */
@Getter
@Setter
public class SysMessageDTO extends SysMessage {

    /**
     * 标题
     */
    @Size(max = 200)
    @NotEmpty
    private String title;

    /**
     * 内容
     */
    @NotEmpty
    private String content;

    /**
     * 类型
     */
    @Size(max = 50)
    @NotEmpty
    private String type;

    /**
     * 类型
     */
    @Pattern(regexp = "[12]")
    @NotEmpty
    private String visibleRange;

    /**
     * 发送时间起始
     */
    private LocalDate sendTimeStart;

    /**
     * 发送时间结束
     */
    private LocalDate sendTimeEnd;

    /**
     * 接收范围分组
     */
    private Map<String, List<SysMessageRangeVO>> rangeByType;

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

    /**
     * 最后ID
     */
    private Long lastId = 0L;
}
