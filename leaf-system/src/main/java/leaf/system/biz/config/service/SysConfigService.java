package leaf.system.biz.config.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import leaf.system.constant.SysRedisKeyConstant;
import leaf.system.constant.message.ResponseMessage;
import leaf.system.enums.CommonEnum;
import leaf.system.biz.config.domain.dto.SysConfigDTO;
import leaf.system.biz.config.domain.po.SysConfigPO;
import leaf.system.biz.config.domain.vo.SysConfigVO;
import leaf.system.biz.config.mapper.SysConfigMapper;
import leaf.system.core.SysUserManager;
import leaf.system.model.ApiResponse;
import leaf.system.util.RedisUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 系统-配置模块 服务类
 * 提示: 修改、删除后需要删除对应缓存
 *
 * @author LiuYF
 * @since 2026-07-01
 */
@Service
public class SysConfigService {
    @Autowired
    private SysConfigMapper mapper;
    @Autowired
    private RedisUtil redisUtil;

    /**
     * 获取单个
     *
     * @param id 数据标识符
     * @return ApiResponse
     */
    public ApiResponse get(String id) {
        SysConfigPO po = mapper.selectOne(
                new LambdaQueryWrapper<SysConfigPO>()
                        .select(
                                SysConfigPO::getId,
                                SysConfigPO::getConfigKey,
                                SysConfigPO::getConfigValue,
                                SysConfigPO::getConfigDesc,
                                SysConfigPO::getConfigType,
                                SysConfigPO::getAccessLevel,
                                SysConfigPO::getMemo
                        )
                        .eq(SysConfigPO::getId, id)
                        .last("limit 1")
        );
        return ApiResponse.success(new SysConfigVO(po));
    }

    /**
     * 获取分页
     *
     * @param dto SysConfigDTO
     * @return ApiResponse
     */
    public ApiResponse getPage(SysConfigDTO dto) {
        // 主表条件构造器
        LambdaQueryWrapper<SysConfigPO> queryWrapper = new LambdaQueryWrapper<SysConfigPO>()
                .select(
                        SysConfigPO::getId,
                        SysConfigPO::getConfigKey,
                        SysConfigPO::getConfigValue,
                        SysConfigPO::getConfigDesc,
                        SysConfigPO::getConfigType,
                        SysConfigPO::getAccessLevel,
                        SysConfigPO::getMemo
                )
                .like(StringUtils.isNotEmpty(dto.getConfigKey()), SysConfigPO::getConfigKey, dto.getConfigKey())
                .like(StringUtils.isNotEmpty(dto.getConfigValue()), SysConfigPO::getConfigValue, dto.getConfigValue())
                .like(StringUtils.isNotEmpty(dto.getConfigDesc()), SysConfigPO::getConfigDesc, dto.getConfigDesc())
                .like(dto.getConfigType() != null, SysConfigPO::getConfigType, dto.getConfigType())
                .like(dto.getAccessLevel() != null, SysConfigPO::getAccessLevel, dto.getAccessLevel())
                .orderBy(true, CommonEnum.Sort.ASC.getCode().equals(dto.getSortOrder()), this.getSortField(dto.getSortColum()));

        // 查询主表
        Page<SysConfigPO> mainPage = mapper.selectPage(new Page<>(dto.getPageNum(), dto.getPageSize()), queryWrapper);
        List<SysConfigVO> mainList = mainPage.getRecords().stream()
                .map(SysConfigVO::new)
                .collect(Collectors.toList());

        return ApiResponse.success(mainList).count(mainPage.getTotal());
    }

    /**
     * 添加
     *
     * @param dto SysConfigDTO
     * @return ApiResponse
     */
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse add(SysConfigDTO dto) {
        SysConfigPO po = new SysConfigPO();
        po.setConfigKey(dto.getConfigKey());
        po.setConfigValue(dto.getConfigValue());
        po.setConfigDesc(dto.getConfigDesc());
        po.setConfigType(dto.getConfigType());
        po.setAccessLevel(dto.getAccessLevel());
        po.setMemo(dto.getMemo());
        int n = mapper.insert(po);
        return n > 0 ? ApiResponse.success(new SysConfigVO(po)) : ApiResponse.error("操作失败");
    }

    /**
     * 修改
     *
     * @param dto SysConfigDTO
     * @return ApiResponse
     */
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse update(SysConfigDTO dto) {
        String backendLoginId = SysUserManager.getLoginId();
        // 校验请求参数
        if (StringUtils.isEmpty(dto.getId())) {
            return ApiResponse.error(ResponseMessage.ID_EMPTY);
        }

        // 查询原来的key
        SysConfigPO old = mapper.selectOne(
                new LambdaQueryWrapper<SysConfigPO>()
                        .select(SysConfigPO::getConfigKey)
                        .eq(SysConfigPO::getId, dto.getId())
        );

        if (old == null) {
            return ApiResponse.error(ResponseMessage.DATA_NOT_EXIST);
        }

        int n = mapper.update(
                new LambdaUpdateWrapper<SysConfigPO>()
                        .set(SysConfigPO::getConfigKey, dto.getConfigKey())
                        .set(SysConfigPO::getConfigValue, dto.getConfigValue())
                        .set(SysConfigPO::getConfigDesc, dto.getConfigDesc())
                        .set(SysConfigPO::getConfigType, dto.getConfigType())
                        .set(SysConfigPO::getAccessLevel, dto.getAccessLevel())
                        .set(SysConfigPO::getMemo, dto.getMemo())
                        .setSql("ls_update_time = now()")
                        .set(SysConfigPO::getLsUpdateBy, backendLoginId)
                        .eq(SysConfigPO::getId, dto.getId())
        );

        if (n > 0) {
            this.deleteCache(old.getConfigKey());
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
        // 查询原来的key
        SysConfigPO old = mapper.selectOne(
                new LambdaQueryWrapper<SysConfigPO>()
                        .select(SysConfigPO::getConfigKey)
                        .eq(SysConfigPO::getId, id)
        );

        if (old == null) {
            return ApiResponse.error(ResponseMessage.DATA_NOT_EXIST);
        }

        int n = mapper.delete(
                new LambdaQueryWrapper<SysConfigPO>()
                        .eq(SysConfigPO::getId, id)
        );

        if (n > 0) {
            this.deleteCache(old.getConfigKey());
            return ApiResponse.success();
        }
        return ApiResponse.error("操作失败");
    }

    /**
     * 获取配置Map(给接口用)[读取缓存]
     *
     * @param keys keys
     * @return ApiResponse
     */
    public ApiResponse getConfigMap(List<String> keys) {
        if (CollectionUtils.isEmpty(keys)) {
            return ApiResponse.success(new HashMap<>());
        }

        // 是否登录
        boolean isBackendLogin = !StringUtils.isEmpty(SysUserManager.getLoginId());

        // 访问等级
        List<String> accessLevelList = new ArrayList<>();
        accessLevelList.add("3");

        if (isBackendLogin) {
            accessLevelList.add("2");
        }

        List<SysConfigVO> result = this.getCacheList(keys, accessLevelList);
        // 处理成map
        // putIfAbsent 允许 value 为 null
        // Collectors.toMap 如果 value 为 null 会抛 NullPointerException
        Map<String, String> resultMap = result.stream()
                .collect(
                        HashMap::new,
                        (map, item) ->
                                map.putIfAbsent(item.getConfigKey(), item.getConfigValue()),
                        HashMap::putAll
                );
        return ApiResponse.success(resultMap);
    }

    /**
     * 保存
     *
     * @param dto SysConfigDTO
     * @return ApiResponse
     */
    public ApiResponse save(SysConfigDTO dto) {
        if (StringUtils.isBlank(dto.getConfigKey())) {
            return ApiResponse.error("key不能为空");
        }

        int n = mapper.update(
                new LambdaUpdateWrapper<SysConfigPO>()
                        .set(SysConfigPO::getConfigValue, dto.getConfigValue())
                        .eq(SysConfigPO::getConfigKey, dto.getConfigKey())
        );

        if (n > 0) {
            this.deleteCache(dto.getConfigKey());
            return ApiResponse.success();
        }
        return ApiResponse.error("保存失败");
    }

    /**
     * 获取配置值(给业务代码用)[读取缓存]
     *
     * @param key 配置键
     * @return 配置值
     */
    public String getConfig(String key) {
        if (StringUtils.isBlank(key)) {
            return null;
        }

        // 1. 读取缓存
        String fullKey = redisUtil.getFullKey(SysRedisKeyConstant.REDIS_SYS_CONFIG_KEY, key);
        SysConfigVO cacheVO = redisUtil.get(fullKey);

        if (cacheVO != null) {
            return cacheVO.getConfigValue();
        }

        // 2. 读取数据库
        SysConfigPO config = mapper.selectOne(
                new LambdaQueryWrapper<SysConfigPO>()
                        .select(SysConfigPO::getConfigKey, SysConfigPO::getConfigValue, SysConfigPO::getAccessLevel)
                        .eq(SysConfigPO::getConfigKey, key)
                        .last("limit 1")
        );

        if (config == null) {
            return null;
        }

        // 3. 写入缓存
        this.cache(new SysConfigVO(config));
        return config.getConfigValue();
    }

    /**
     * 获取配置Map(给业务代码用)[读取缓存]
     *
     * @param keys 配置键数组
     * @return 配置键 -> 配置值
     */
    public Map<String, String> getConfigMap(String ... keys) {
        List<String> keyList = List.of(keys);

        if (CollectionUtils.isEmpty(keyList)) {
            return new HashMap<>();
        }

        List<SysConfigVO> result = this.getCacheList(keyList, null);
        // 处理成map
        // putIfAbsent 允许 value 为 null
        // Collectors.toMap 如果 value 为 null 会抛 NullPointerException
        return result.stream()
                .collect(
                        HashMap::new,
                        (map, item) -> map.putIfAbsent(
                                item.getConfigKey(),
                                item.getConfigValue()
                        ),
                        HashMap::putAll
                );
    }

    /**
     * 缓存
     * TTL: 720 ~ 1440(分钟)
     *
     * @param vo 缓存对象
     */
    public void cache(SysConfigVO vo) {
        redisUtil.set(
                redisUtil.getFullKey(SysRedisKeyConstant.REDIS_SYS_CONFIG_KEY, vo.getConfigKey()),
                vo,
                new Random().nextInt(721) + 720,
                TimeUnit.MINUTES);
    }

    /**
     * 删除缓存
     *
     * @param key key
     */
    public void deleteCache(String key) {
        redisUtil.delete(redisUtil.getFullKey(SysRedisKeyConstant.REDIS_SYS_CONFIG_KEY, key));
    }

    /**
     * 缓存读取
     * 如果缓存不存在, 则从数据库读取并缓存
     *
     * @param keys keys
     * @param accessLevelList 访问级别列表(为空查询全部)
     * @return List<SysConfigVO>
     */
    private List<SysConfigVO> getCacheList(List<String> keys, List<String> accessLevelList) {
        // 1. 批量读取缓存
        List<String> fullKeys = keys.stream()
                .map(item -> redisUtil.getFullKey(SysRedisKeyConstant.REDIS_SYS_CONFIG_KEY, item))
                .toList();
        List<SysConfigVO> cacheVOList = redisUtil.getMulti(fullKeys);

        List<SysConfigVO> result = new ArrayList<>();

        // 没有命中缓存的key
        List<String> missKeys = new ArrayList<>();

        for (int i = 0; i < keys.size(); i++) {
            SysConfigVO value = cacheVOList.get(i);

            if (value != null)
            // 命中缓存
            {
                if (CollectionUtils.isEmpty(accessLevelList) ||
                        accessLevelList.contains(value.getAccessLevel())) {
                    result.add(value);
                }
            } else
            // 未命中缓存
            {
                missKeys.add(keys.get(i));
            }
        }

        // 2. 查询未命中缓存的数据
        if (!missKeys.isEmpty()) {
            mapper.selectList(
                    new LambdaQueryWrapper<SysConfigPO>()
                            .select(
                                    SysConfigPO::getConfigKey,
                                    SysConfigPO::getConfigValue,
                                    SysConfigPO::getAccessLevel)
                            .in(
                                    !CollectionUtils.isEmpty(accessLevelList),
                                    SysConfigPO::getAccessLevel,
                                    accessLevelList)
                            .in(SysConfigPO::getConfigKey, keys)
            ).stream().map(SysConfigVO::new).forEach(item -> {
                // 写入缓存
                this.cache(item);
                result.add(item);
            });
        }
        return result;
    }

    /**
     * 将前端字段名映射到实体属性
     * 防止SQL注入和非法的字段访问
     *
     * @param fieldName 字段名
     * @return SFunction
     */
    private SFunction<SysConfigPO, ?> getSortField(String fieldName) {
        if (StringUtils.isEmpty(fieldName)) {
            return SysConfigPO::getId;
        }
        return switch (fieldName) {
            case "id" -> SysConfigPO::getId;
            case "configKey" -> SysConfigPO::getConfigKey;
            case "configDesc" -> SysConfigPO::getConfigDesc;
            case "configType" -> SysConfigPO::getConfigType;
            case "accessLevel" -> SysConfigPO::getAccessLevel;
            // 默认排序字段
            default -> SysConfigPO::getId;
        };
    }
}
