package leaf.system.biz.datadict.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import leaf.system.biz.datadict.domain.po.SysDataDictItemPO;
import leaf.system.biz.datadict.domain.vo.SysDataDictItemVO;
import leaf.system.biz.datadict.mapper.SysDataDictItemMapper;
import leaf.system.constant.SysRedisKeyConstant;
import leaf.system.constant.message.ResponseMessage;
import leaf.system.util.RedisUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import leaf.system.enums.CommonEnum;
import leaf.system.core.SysUserManager;
import leaf.system.model.ApiResponse;
import leaf.system.biz.datadict.domain.dto.SysDataDictDTO;
import leaf.system.biz.datadict.domain.vo.SysDataDictVO;
import leaf.system.biz.datadict.domain.po.SysDataDictPO;
import leaf.system.biz.datadict.mapper.SysDataDictMapper;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 系统-数据字典模块 服务类
 * 提示: 修改、删除后需要删除对应缓存
 *
 * @author LiuYF
 * @since 2026-11-29
 */
@Service
public class SysDataDictService {
    @Autowired
    private SysDataDictMapper mapper;
    @Autowired
    private SysDataDictItemMapper dataDictItemMapper;

    @Autowired
    private RedisUtil redisUtil;

    /**
     * 获取单个
     *
     * @param id 数据标识符
     * @return ApiResponse
     */
    public ApiResponse get(String id) {
        SysDataDictPO po = mapper.selectOne(
                new LambdaQueryWrapper<SysDataDictPO>()
                        .select(
                                SysDataDictPO::getId,
                                SysDataDictPO::getCode,
                                SysDataDictPO::getName,
                                SysDataDictPO::getIsEnable,
                                SysDataDictPO::getMemo
                        )
                        .eq(SysDataDictPO::getId, id)
                        .last("limit 1")
        );
        return ApiResponse.success(new SysDataDictVO(po));
    }

    /**
     * 获取分页
     *
     * @param dto SysDataDictDTO
     * @return ApiResponse
     */
    public ApiResponse getPage(SysDataDictDTO dto) {
        // 主表条件构造器
        LambdaQueryWrapper<SysDataDictPO> queryWrapper = new LambdaQueryWrapper<SysDataDictPO>()
                .select(
                        SysDataDictPO::getId,
                        SysDataDictPO::getCode,
                        SysDataDictPO::getName,
                        SysDataDictPO::getIsEnable,
                        SysDataDictPO::getMemo
                )
                .like(StringUtils.isNotEmpty(dto.getId()), SysDataDictPO::getId, dto.getId())
                .like(StringUtils.isNotEmpty(dto.getCode()), SysDataDictPO::getCode, dto.getCode())
                .like(StringUtils.isNotEmpty(dto.getName()), SysDataDictPO::getName, dto.getName())
                .like(StringUtils.isNotEmpty(dto.getIsEnable()), SysDataDictPO::getIsEnable, dto.getIsEnable())
                .orderBy(true, CommonEnum.Sort.ASC.getCode().equals(dto.getSortOrder()), this.getSortField(dto.getSortColum()));

        // 查询主表
        Page<SysDataDictPO> mainPage = mapper.selectPage(new Page<>(dto.getPageNum(), dto.getPageSize()), queryWrapper);
        List<SysDataDictVO> mainList = mainPage.getRecords().stream()
                .map(SysDataDictVO::new)
                .collect(Collectors.toList());

        return ApiResponse.success(mainList).count(mainPage.getTotal());
    }

    /**
     * 添加
     *
     * @param dto SysDataDictDTO
     * @return ApiResponse
     */
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse add(SysDataDictDTO dto) {
        // code 判重
        Long count = mapper.selectCount(
                new LambdaQueryWrapper<SysDataDictPO>()
                        .eq(SysDataDictPO::getCode, dto.getCode())
        );

        if(count > 0) {
            return ApiResponse.error("编码已存在");
        }

        SysDataDictPO po = new SysDataDictPO();
        po.setCode(dto.getCode());
        po.setName(dto.getName());
        po.setIsEnable(dto.getIsEnable());
        po.setMemo(dto.getMemo());
        int n = mapper.insert(po);
        return n > 0 ? ApiResponse.success(new SysDataDictVO(po)) : ApiResponse.error("操作失败");
    }

    /**
     * 修改
     *
     * @param dto SysDataDictDTO
     * @return ApiResponse
     */
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse update(SysDataDictDTO dto) {
        String backendLoginId = SysUserManager.getLoginId();
        // 校验请求参数
        if (StringUtils.isEmpty(dto.getId())) {
            return ApiResponse.error(ResponseMessage.ID_EMPTY);
        }

        // 查询原来的code
        SysDataDictPO old = mapper.selectOne(
                new LambdaQueryWrapper<SysDataDictPO>()
                        .select(SysDataDictPO::getCode)
                        .eq(SysDataDictPO::getId, dto.getId())
        );

        if (old == null) {
            return ApiResponse.error(ResponseMessage.DATA_NOT_EXIST);
        }

        // code 判重
        long count = mapper.selectCount(
                new LambdaQueryWrapper<SysDataDictPO>()
                        .eq(SysDataDictPO::getCode, dto.getCode())
                        .ne(SysDataDictPO::getId, dto.getId())
        );

        if (count > 0) {
            return ApiResponse.error("编码已存在");
        }

        int n = mapper.update(
                new LambdaUpdateWrapper<SysDataDictPO>()
                        .set(SysDataDictPO::getCode, dto.getCode())
                        .set(SysDataDictPO::getName, dto.getName())
                        .set(SysDataDictPO::getIsEnable, dto.getIsEnable())
                        .set(SysDataDictPO::getMemo, dto.getMemo())
                        .setSql("ls_update_time = now()")
                        .set(SysDataDictPO::getLsUpdateBy, backendLoginId)
                        .eq(SysDataDictPO::getId, dto.getId())
        );
        if (n > 0) {
            this.deleteCache(old.getCode());
            return ApiResponse.success();
        }
        return ApiResponse.error("操作失败");
    }

    /**
     * 删除
     *
     * @param id id 数据标识符
     * @return ApiResponse
     */
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse delete(String id) {
        // 查询原来的code
        SysDataDictPO old = mapper.selectOne(
                new LambdaQueryWrapper<SysDataDictPO>()
                        .select(SysDataDictPO::getCode)
                        .eq(SysDataDictPO::getId, id)
        );

        if (old == null) {
            return ApiResponse.error(ResponseMessage.DATA_NOT_EXIST);
        }

        int n = mapper.delete(
                new LambdaQueryWrapper<SysDataDictPO>()
                        .eq(SysDataDictPO::getId, id)
        );

        if (n > 0) {
            this.deleteCache(old.getCode());
            return ApiResponse.success();
        }
        return ApiResponse.error("操作失败");
    }

    /**
     * 通过编码获取字典(给接口/业务用)[读取缓存]
     *
     * @param code 编码
     * @return List<SysDataDictItemVO>
     */
    public List<SysDataDictItemVO> getDictByCode(String code) {
        String fullKey = redisUtil.getFullKey(SysRedisKeyConstant.REDIS_SYS_DATA_DICT_KEY, code);
        // 1. 读取缓存
        List<SysDataDictItemVO> cacheVOList = redisUtil.getList(fullKey);

        if (!CollectionUtils.isEmpty(cacheVOList)) {
            return cacheVOList;
        }

        // 2. 查询字典
        SysDataDictPO dict = mapper.selectOne(
                new LambdaQueryWrapper<SysDataDictPO>()
                        .select(SysDataDictPO::getId)
                        .eq(SysDataDictPO::getCode, code)
                        .eq(SysDataDictPO::getIsEnable, CommonEnum.YesNo.YES.getCode())
                        .last("limit 1")
        );

        if (dict == null) {
            return new ArrayList<>();
        }

        // 2. 查询字典项
        List<SysDataDictItemVO> itemList = dataDictItemMapper.selectList(
                new LambdaQueryWrapper<SysDataDictItemPO>()
                        .select(
                                SysDataDictItemPO::getId,
                                SysDataDictItemPO::getName,
                                SysDataDictItemPO::getValue,
                                SysDataDictItemPO::getExpansion)
                        .eq(SysDataDictItemPO::getDictId, dict.getId())
                        .eq(SysDataDictItemPO::getIsEnable, CommonEnum.YesNo.YES.getCode())
                        .orderByDesc(SysDataDictItemPO::getSort)
        ).stream().map(SysDataDictItemVO::new).toList();

        // 写入缓存
        this.cache(code, itemList);
        return itemList;
    }

    /**
     * 缓存
     * TTL: 720 ~ 1440(分钟)
     *
     * @param key key
     * @param itemList 缓存对象
     */
    public void cache(String key, List<SysDataDictItemVO> itemList) {
        String fullKey = redisUtil.getFullKey(SysRedisKeyConstant.REDIS_SYS_DATA_DICT_KEY, key);
        redisUtil.setList(fullKey, itemList);
        redisUtil.expire(fullKey, new Random().nextInt(721) + 720, TimeUnit.MINUTES);
    }

    /**
     * 删除缓存
     *
     * @param key key
     */
    public void deleteCache(String key) {
        redisUtil.delete(redisUtil.getFullKey(SysRedisKeyConstant.REDIS_SYS_DATA_DICT_KEY, key));
    }

    /**
     * 将前端字段名映射到实体属性
     * 防止SQL注入和非法的字段访问
     *
     * @param fieldName 字段名
     * @return SFunction
     */
    private SFunction<SysDataDictPO, ?> getSortField(String fieldName) {
        if (StringUtils.isEmpty(fieldName)) {
            return SysDataDictPO::getId;
        }
        return switch (fieldName) {
            case "id" -> SysDataDictPO::getId;
            case "code" -> SysDataDictPO::getCode;
            case "name" -> SysDataDictPO::getName;
            case "isenable" -> SysDataDictPO::getIsEnable;
            // 默认排序字段
            default -> SysDataDictPO::getId;
        };
    }
}
