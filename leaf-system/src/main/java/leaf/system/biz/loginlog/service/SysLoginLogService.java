package leaf.system.biz.loginlog.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.servlet.http.HttpServletRequest;
import leaf.system.biz.user.domain.po.SysUserPO;
import leaf.system.biz.user.mapper.SysUserMapper;
import leaf.system.util.ClientIpUtil;
import leaf.system.util.HttpUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import leaf.system.enums.CommonEnum;
import leaf.system.model.ApiResponse;
import leaf.system.biz.loginlog.domain.dto.SysLoginLogDTO;
import leaf.system.biz.loginlog.domain.vo.SysLoginLogVO;
import leaf.system.biz.loginlog.domain.po.SysLoginLogPO;
import leaf.system.biz.loginlog.mapper.SysLoginLogMapper;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 系统-登录日志模块 服务类
 *
 * @author LiuYF
 * @since 2026-12-28
 */
@Service
public class SysLoginLogService {
    @Autowired
    private SysLoginLogMapper mapper;
    @Autowired
    private SysUserMapper userMapper;

    /**
     * 获取单个
     *
     * @param id 数据标识符
     * @return ApiResponse
     */
    public ApiResponse get(String id) {
        SysLoginLogPO po = mapper.selectOne(
                new LambdaQueryWrapper<SysLoginLogPO>()
                        .select(
                                SysLoginLogPO::getId,
                                SysLoginLogPO::getUserId,
                                SysLoginLogPO::getAccount,
                                SysLoginLogPO::getLoginTime,
                                SysLoginLogPO::getLoginIp,
                                SysLoginLogPO::getLoginIpRegion,
                                SysLoginLogPO::getUserAgent,
                                SysLoginLogPO::getResult,
                                SysLoginLogPO::getMemo
                        )
                        .eq(SysLoginLogPO::getId, id)
                        .last("limit 1")
        );
        SysLoginLogVO result = new SysLoginLogVO(po);

        if (result != null) {
            // 查询用户信息
            SysUserPO userPO = userMapper.selectOne(
                    new LambdaQueryWrapper<SysUserPO>()
                            .select(SysUserPO::getId, SysUserPO::getName)
                            .eq(SysUserPO::getId, result.getUserId())
            );
            if (userPO != null) {
                result.setUserName(userPO.getName());
            }
        }

        return ApiResponse.success(result);
    }

    /**
     * 获取分页
     *
     * @param dto SysLoginLogDTO
     * @return ApiResponse
     */
    public ApiResponse getPage(SysLoginLogDTO dto) {
        // 主表条件构造器
        LambdaQueryWrapper<SysLoginLogPO> queryWrapper = new LambdaQueryWrapper<SysLoginLogPO>()
                .select(
                        SysLoginLogPO::getId,
                        SysLoginLogPO::getUserId,
                        SysLoginLogPO::getAccount,
                        SysLoginLogPO::getLoginTime,
                        SysLoginLogPO::getLoginIp,
                        SysLoginLogPO::getLoginIpRegion,
                        SysLoginLogPO::getUserAgent,
                        SysLoginLogPO::getResult,
                        SysLoginLogPO::getMemo
                )
                .eq(dto.getUserId() != null, SysLoginLogPO::getUserId, dto.getUserId())
                .like(StringUtils.isNotEmpty(dto.getAccount()), SysLoginLogPO::getAccount, dto.getAccount())
                .between(
                        dto.getLoginTimeStart() != null && dto.getLoginTimeEnd() != null,
                        SysLoginLogPO::getLoginTime,
                        dto.getLoginTimeStart(),
                        // 结束天数加 1
                        dto.getLoginTimeEnd() != null ? dto.getLoginTimeEnd().plusDays(1) : null)
                .like(StringUtils.isNotEmpty(dto.getLoginIp()), SysLoginLogPO::getLoginIp, dto.getLoginIp())
                .like(StringUtils.isNotEmpty(dto.getLoginIpRegion()), SysLoginLogPO::getLoginIpRegion, dto.getLoginIpRegion())
                .orderBy(true, CommonEnum.Sort.ASC.getCode().equals(dto.getSortOrder()), this.getSortField(dto.getSortColum()));

        // 查询主表
        Page<SysLoginLogPO> mainPage = mapper.selectPage(new Page<>(dto.getPageNum(), dto.getPageSize()), queryWrapper);
        List<SysLoginLogPO> mainList = mainPage.getRecords();

        // 提取用户ID
        Set<String> userIdSet = mainList.stream().map(SysLoginLogPO::getUserId).collect(Collectors.toSet());

        // 查询用户
        Map<String, String> userNameById;

        if (CollectionUtils.isNotEmpty(userIdSet)) {
            userNameById = userMapper.selectList(
                    new LambdaQueryWrapper<SysUserPO>()
                            .select(SysUserPO::getId, SysUserPO::getName)
                            .in(SysUserPO::getId, userIdSet)
            ).stream()
                    .collect(Collectors.toMap(
                            SysUserPO::getId,
                            SysUserPO::getName,
                            (oldVal, newVal) -> oldVal)
                    );
        } else {
            userNameById = new HashMap<>();
        }
        
        // 组装数据
        List<SysLoginLogVO> result = new ArrayList<>();
        
        for (SysLoginLogPO po : mainList) {
            SysLoginLogVO vo = new SysLoginLogVO(po);
            vo.setUserName(userNameById.get(po.getUserId()));
            result.add(vo);
        }
        return ApiResponse.success(result).count(mainPage.getTotal());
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
                new LambdaQueryWrapper<SysLoginLogPO>()
                        .eq(SysLoginLogPO::getId, id)
        );
        return n > 0 ? ApiResponse.success() : ApiResponse.error("操作失败");
    }

    /**
     * 写入登录日志
     *
     * @param userId 用户ID
     * @param account 账号
     * @param result 结果
     * @param memo 备注
     * @return int
     */
    public int write(
            String userId,
            String account,
            String result,
            String memo) {
        HttpServletRequest request = HttpUtil.request();
        SysLoginLogPO po = new SysLoginLogPO();
        po.setUserId(userId);
        po.setAccount(account);
        po.setLoginTime(LocalDateTime.now());
        po.setLoginIp(ClientIpUtil.getClientIp(request));
        po.setLoginIpRegion(null);
        po.setUserAgent(request.getHeader("User-Agent"));
        po.setResult(result);
        po.setMemo(memo);
        return mapper.insert(po);
    }

    /**
     * 将前端字段名映射到实体属性
     * 防止SQL注入和非法的字段访问
     *
     * @param fieldName 字段名
     * @return SFunction
     */
    private SFunction<SysLoginLogPO, ?> getSortField(String fieldName) {
        if (StringUtils.isEmpty(fieldName)) {
            return SysLoginLogPO::getId;
        }
        return switch (fieldName) {
            case "id" -> SysLoginLogPO::getId;
            case "userId" -> SysLoginLogPO::getUserId;
            case "account" -> SysLoginLogPO::getAccount;
            case "loginTime" -> SysLoginLogPO::getLoginTime;
            case "loginIp" -> SysLoginLogPO::getLoginIp;
            // 默认排序字段
            default -> SysLoginLogPO::getId;
        };
    }
}
