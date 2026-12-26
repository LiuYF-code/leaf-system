package leaf.system.biz.dept.domain.vo;

import leaf.system.biz.dept.domain.SysDept;
import leaf.system.biz.dept.domain.po.SysDeptPO;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.NoArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.BeanUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * 系统-部门模块 VO
 *
 * @author LiuYF
 * @since 2026-12-22
 */
@Getter
@Setter
@NoArgsConstructor
public class SysDeptVO extends SysDept {
    public SysDeptVO(SysDeptPO po) {
        BeanUtils.copyProperties(po, this);
    }

    /**
     * 负责人名称
     */
    private String managerName;

    /**
     * 子部门
     */
    private List<SysDeptVO> children;
}
