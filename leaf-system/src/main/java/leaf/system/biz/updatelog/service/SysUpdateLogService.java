package leaf.system.biz.updatelog.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import leaf.system.biz.datadict.service.SysDataDictService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import leaf.system.enums.CommonEnum;
import leaf.system.constant.message.ResponseMessage;
import leaf.system.model.ApiResponse;
import leaf.system.biz.updatelog.domain.dto.SysUpdateLogDTO;
import leaf.system.biz.updatelog.domain.vo.SysUpdateLogVO;
import leaf.system.biz.updatelog.domain.po.SysUpdateLogPO;
import leaf.system.biz.updatelog.mapper.SysUpdateLogMapper;

import java.util.*;

/**
 * 系统-更新日志模块 服务类
 *
 * @author LiuYF 
 * @since 2026-12-26
 */
@Service
public class SysUpdateLogService {
    @Autowired
    private SysUpdateLogMapper mapper;
    @Autowired
    private SysDataDictService dictService;

    /**
     * 获取单个
     *
     * @param id 数据标识符
     * @return ApiResponse
     */
    public ApiResponse get(String id) {
        SysUpdateLogPO po = mapper.selectOne(
                new LambdaQueryWrapper<SysUpdateLogPO>()
                        .select(
                                SysUpdateLogPO::getId,
                                SysUpdateLogPO::getPlatform,
                                SysUpdateLogPO::getVersion,
                                SysUpdateLogPO::getContent,
                                SysUpdateLogPO::getType,
                                SysUpdateLogPO::getReleaseDate,
                                SysUpdateLogPO::getIsReleased,
                                SysUpdateLogPO::getIsForce,
                                SysUpdateLogPO::getMinVersion,
                                SysUpdateLogPO::getUrl,
                                SysUpdateLogPO::getMemo
                        )
                        .eq(SysUpdateLogPO::getId, id)
                        .last("limit 1")
        );
        return ApiResponse.success(new SysUpdateLogVO(po));
    }

    /**
     * 获取分页
     *
     * @param dto SysUpdateLogDTO
     * @return ApiResponse
     */
    public ApiResponse getPage(SysUpdateLogDTO dto) {
        // 主表条件构造器
        LambdaQueryWrapper<SysUpdateLogPO> queryWrapper = new LambdaQueryWrapper<SysUpdateLogPO>()
                .select(
                        SysUpdateLogPO::getId,
                        SysUpdateLogPO::getPlatform,
                        SysUpdateLogPO::getVersion,
                        SysUpdateLogPO::getContent,
                        SysUpdateLogPO::getType,
                        SysUpdateLogPO::getReleaseDate,
                        SysUpdateLogPO::getIsReleased,
                        SysUpdateLogPO::getIsForce,
                        SysUpdateLogPO::getMinVersion,
                        SysUpdateLogPO::getUrl,
                        SysUpdateLogPO::getMemo
                )
                .like(StringUtils.isNotEmpty(dto.getVersion()), SysUpdateLogPO::getVersion, dto.getVersion())
                .like(StringUtils.isNotEmpty(dto.getType()), SysUpdateLogPO::getType, dto.getType())
                .like(dto.getReleaseDate() != null, SysUpdateLogPO::getReleaseDate, dto.getReleaseDate())
                .like(StringUtils.isNotEmpty(dto.getIsReleased()), SysUpdateLogPO::getIsReleased, dto.getIsReleased())
                .like(StringUtils.isNotEmpty(dto.getIsForce()), SysUpdateLogPO::getIsForce, dto.getIsForce())
                .orderBy(true, CommonEnum.Sort.ASC.getCode().equals(dto.getSortOrder()), this.getSortField(dto.getSortColum()));

        // 查询主表
        Page<SysUpdateLogPO> mainPage = mapper.selectPage(new Page<>(dto.getPageNum(), dto.getPageSize()), queryWrapper);
        List<SysUpdateLogPO> mainList = mainPage.getRecords();

        // 提取平台
        List<String> platformList = mainList.stream().map(SysUpdateLogPO::getPlatform).distinct().toList();

        // 查询平台数据字典
        Map<String, String> platformMap = dictService.getDictByCode("SYS_UPDATELOG_PLATFORM")
                .stream().collect(
                        HashMap::new,
                        (map, item) ->
                                map.putIfAbsent(item.getValue(), item.getName()),
                        HashMap::putAll
                );

        // 组装数据
        List<SysUpdateLogVO> result = new ArrayList<>();

        mainList.forEach(item -> {
            SysUpdateLogVO vo = new SysUpdateLogVO(item);
            vo.setPlatformName(platformMap.get(vo.getPlatform()));
            result.add(vo);
        });
        return ApiResponse.success(result).count(mainPage.getTotal());
    }

    /**
     * 添加
     *
     * @param dto SysUpdateLogDTO
     * @return ApiResponse
     */
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse add(SysUpdateLogDTO dto) {
        SysUpdateLogPO po = new SysUpdateLogPO();
        po.setPlatform(dto.getPlatform());
        po.setVersion(dto.getVersion());
        po.setContent(dto.getContent());
        po.setType(dto.getType());
        po.setReleaseDate(dto.getReleaseDate());
        po.setIsReleased(dto.getIsReleased());
        po.setIsForce(dto.getIsForce());
        po.setMinVersion(dto.getMinVersion());
        po.setUrl(dto.getUrl());
        po.setMemo(dto.getMemo());
        int n = mapper.insert(po);
        return n > 0 ? ApiResponse.success(new SysUpdateLogVO(po)) : ApiResponse.error("操作失败");
    }

    /**
     * 修改
     *
     * @param dto SysUpdateLogDTO
     * @return ApiResponse
     */
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse update(SysUpdateLogDTO dto) {
        // 校验请求参数
        if (StringUtils.isEmpty(dto.getId())) {
            return ApiResponse.error(ResponseMessage.ID_EMPTY);
        }

        int n = mapper.update(
                // 必须传 PO 才能触发修改时间的自动填充
                new SysUpdateLogPO(),
                new LambdaUpdateWrapper<SysUpdateLogPO>()
                        .set(SysUpdateLogPO::getPlatform, dto.getPlatform())
                        .set(SysUpdateLogPO::getVersion, dto.getVersion())
                        .set(SysUpdateLogPO::getContent, dto.getContent())
                        .set(SysUpdateLogPO::getType, dto.getType())
                        .set(SysUpdateLogPO::getReleaseDate, dto.getReleaseDate())
                        .set(SysUpdateLogPO::getIsReleased, dto.getIsReleased())
                        .set(SysUpdateLogPO::getIsForce, dto.getIsForce())
                        .set(SysUpdateLogPO::getMinVersion, dto.getMinVersion())
                        .set(SysUpdateLogPO::getUrl, dto.getUrl())
                        .set(SysUpdateLogPO::getMemo, dto.getMemo())
                        .eq(SysUpdateLogPO::getId, dto.getId())
        );
        return n > 0 ? ApiResponse.success() : ApiResponse.error("操作失败");
    }

    /**
     * 删除
     *
     * @param id id 数据标识符
     * @return ApiResponse
     */
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse delete(String id) {
        int n = mapper.delete(
                new LambdaQueryWrapper<SysUpdateLogPO>()
                        .eq(SysUpdateLogPO::getId, id)
        );
        return n > 0 ? ApiResponse.success() : ApiResponse.error("操作失败");
    }

    /**
     * 将前端字段名映射到实体属性
     * 防止SQL注入和非法的字段访问
     *
     * @param fieldName 字段名
     * @return SFunction
     */
    private SFunction<SysUpdateLogPO, ?> getSortField(String fieldName) {
        if (StringUtils.isEmpty(fieldName)) {
            return SysUpdateLogPO::getId;
        }
        return switch (fieldName) {
            case "version" -> SysUpdateLogPO::getVersion;
            case "releaseDate" -> SysUpdateLogPO::getReleaseDate;
            // 默认排序字段
            default -> SysUpdateLogPO::getId;
        };
    }
}
