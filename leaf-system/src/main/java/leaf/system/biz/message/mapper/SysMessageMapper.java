package leaf.system.biz.message.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import leaf.system.biz.message.domain.dto.SysMessageDTO;
import leaf.system.biz.message.domain.po.SysMessagePO;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 系统-消息模块 Mapper
 *
 * @author LiuYF
 * @since 2026-12-08
 */
@Mapper
public interface SysMessageMapper extends BaseMapper<SysMessagePO> {
    /**
     * 通过用户获取单个
     *
     * @param messageId 消息ID
     * @param userId 用户ID
     * @param roleIdList 角色ID列表
     * @param deptId 部门ID
     * @return
     */
    SysMessagePO getByUser(
            @Param("messageId") String messageId,
            @Param("userId") String userId,
            @Param("roleIdList") List<String> roleIdList,
            @Param("deptId") Integer deptId);

    /**
     * 通过用户获取数量
     *
     * @param userId 用户ID
     * @param roleIdList 角色ID列表
     * @param deptId 部门ID
     * @return
     */
    Map<String, Object> getCountByUser(
            @Param("userId") String userId,
            @Param("roleIdList") List<String> roleIdList,
            @Param("deptId") Integer deptId);

    /**
     * 通过用户分页查询
     *
     * @param userId 用户ID
     * @param roleIdList 角色ID列表
     * @param deptId 部门ID
     * @param lastId 最后一条ID
     * @param pageSize 页大小
     * @return
     */
    List<SysMessagePO> getPageByUser(
            @Param("params") SysMessageDTO dto,
            @Param("userId") String userId,
            @Param("roleIdList") List<String> roleIdList,
            @Param("deptId") Integer deptId,
            @Param("lastId") Long lastId,
            @Param("pageSize") Integer pageSize);
}
