package leaf.system.biz.post.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import leaf.system.biz.post.domain.po.SysPostPO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * 系统-岗位模块 Mapper
 *
 * @author LiuYF
 * @since 2026-12-21
 */
@Mapper
public interface SysPostMapper extends BaseMapper<SysPostPO> {
    /**
     * 获取最大排序
     *
     * @return 最大排序
     */
    @Select("select max(sort) from sys_post")
    int getMaxSort();

    @Update("""
        update sys_post
        set sort = sort - 1
        where sort > #{sort}
            and sort <= #{newSort}
    """)
    int updateSortReduce(int sort, int newSort);

    @Update("""
        update sys_post
        set sort = sort + 1
        where sort < #{sort}
            and sort >= #{newSort}
    """)
    int updateSortAdd(int sort, int newSort);
}
