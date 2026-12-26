package leaf.system.biz.datadict.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import leaf.system.biz.datadict.domain.po.SysDataDictItemPO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 系统-数据字典项模块 Mapper
 *
 * @author LiuYF
 * @since 2026-11-29
 */
@Mapper
public interface SysDataDictItemMapper extends BaseMapper<SysDataDictItemPO> {
}
