package leaf.system.biz.devdoc.mapper;

import leaf.system.biz.devdoc.domain.dto.SysDBInfoDTO;
import leaf.system.biz.devdoc.domain.po.SysDBInfoPO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统-开发文档模块 Mapper
 *
 * @author LiuYF
 * @since 2026-07-09
 */
@Mapper
public interface SysDevDocMapper {
    List<SysDBInfoPO> getDBTableInfoList(@Param("dto") SysDBInfoDTO dto);

    List<SysDBInfoPO> getDBTableFieldInfo(@Param("tableNameList") List<String> tableNameList);
}
