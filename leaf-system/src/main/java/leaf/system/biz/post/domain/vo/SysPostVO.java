package leaf.system.biz.post.domain.vo;

import leaf.system.biz.post.domain.SysPost;
import leaf.system.biz.post.domain.po.SysPostPO;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.NoArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.BeanUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 系统-岗位模块 VO
 *
 * @author LiuYF
 * @since 2026-12-21
 */
@Getter
@Setter
@NoArgsConstructor
public class SysPostVO extends SysPost {
    public SysPostVO(SysPostPO po) {
        BeanUtils.copyProperties(po, this);
    }
}
