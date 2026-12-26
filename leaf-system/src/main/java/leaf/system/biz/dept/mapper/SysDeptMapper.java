package leaf.system.biz.dept.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import leaf.system.biz.dept.domain.po.SysDeptPO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统-部门模块 Mapper
 *
 * @author LiuYF
 * @since 2026-12-22
 */
@Mapper
public interface SysDeptMapper extends BaseMapper<SysDeptPO> {
    int batchUpdateIdPath(@Param("list") List<SysDeptPO> list);
}
