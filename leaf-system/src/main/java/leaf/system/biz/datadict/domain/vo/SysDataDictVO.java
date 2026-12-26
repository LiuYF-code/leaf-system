package leaf.system.biz.datadict.domain.vo;

import leaf.system.biz.datadict.domain.SysDataDict;
import leaf.system.biz.datadict.domain.po.SysDataDictPO;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.NoArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.BeanUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 系统-数据字典模块 VO
 *
 * @author LiuYF
 * @since 2026-11-29
 */
@Getter
@Setter
@NoArgsConstructor
public class SysDataDictVO extends SysDataDict {
    public SysDataDictVO(SysDataDictPO po) {
        BeanUtils.copyProperties(po, this);
    }
}
