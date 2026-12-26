package leaf.system.biz.devdoc.service;

import cn.hutool.core.bean.BeanUtil;
import leaf.system.biz.devdoc.domain.dto.SysDBInfoDTO;
import leaf.system.biz.devdoc.domain.po.SysDBInfoPO;
import leaf.system.biz.devdoc.mapper.SysDevDocMapper;
import leaf.system.model.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 系统-开发文档模块 服务类
 *
 * @author LiuYF
 * @since 2026-12-26
 */
@Service
public class SysDevDocService {
    @Autowired
    private SysDevDocMapper mapper;

    /**
     * 获取数据库信息
     *
     * @return ApiResponse
     */
    public ApiResponse getDBInfo() {
        // 1. 查询表格信息
        List<SysDBInfoPO> tableList = 
                mapper.getDBTableInfoList(
                SysDBInfoDTO.builder()
                        .sortColum("table_name")
                        .sortOrder("asc")
                        .build()
        );
        
        // 2. 查询字段信息
        List<SysDBInfoPO> fieldList = mapper.getDBTableFieldInfo(null);
        Map<String, List<SysDBInfoPO>> fieldGroupByTable = fieldList.stream()
                .collect(Collectors.groupingBy(
                        item -> item.get("tableName"),
                        Collectors.mapping(item -> item, Collectors.toList())
                ));

        // 3. 组装数据
        List<Map<String, Object>> result = new ArrayList<>();

        for (SysDBInfoPO table : tableList) {
            Map<String, Object> tableMap = BeanUtil.beanToMap(table);
            tableMap.put("columnList", fieldGroupByTable.get(table.get("tableName")));
            result.add(tableMap);
        }
        return ApiResponse.success(result);
    }
}
