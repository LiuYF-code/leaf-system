package leaf.system.biz.message.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import leaf.system.biz.datadict.service.SysDataDictService;
import leaf.system.biz.message.domain.po.SysMessageRangePO;
import leaf.system.biz.message.domain.vo.SysMessageMyMessageVO;
import leaf.system.biz.message.domain.vo.SysMessageRangeVO;
import leaf.system.biz.message.mapper.SysMessageRangeMapper;
import leaf.system.biz.user.domain.po.SysUserPO;
import leaf.system.biz.user.domain.vo.SysUserVO;
import leaf.system.biz.user.mapper.SysUserMapper;
import leaf.system.util.base.BeanUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import leaf.system.enums.CommonEnum;
import leaf.system.constant.message.ResponseMessage;
import leaf.system.core.SysUserManager;
import leaf.system.model.ApiResponse;
import leaf.system.biz.message.domain.dto.SysMessageDTO;
import leaf.system.biz.message.domain.vo.SysMessageVO;
import leaf.system.biz.message.domain.po.SysMessagePO;
import leaf.system.biz.message.mapper.SysMessageMapper;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 系统-消息模块 服务类
 *
 * @author LiuYF
 * @since 2026-12-08
 */
@Service
public class SysMessageService {
    @Autowired
    private SysMessageMapper mapper;
    @Autowired
    private SysMessageRangeService messageRangeService;
    @Autowired
    private SysMessageRangeMapper messageRangeMapper;
    @Autowired
    private SysMessageUserService messageUserService;
    @Autowired
    private SysUserMapper userMapper;
    @Autowired
    private SysDataDictService dataDictService;

    /**
     * 获取我的消息
     *
     * @param id 数据标识符
     * @return ApiResponse
     */
    public ApiResponse getMyMessage(String id) {
        SysUserVO userVO = SysUserManager.getCurrent().getUser();

        // 角色ID列表
        List<String> roleIdList = SysUserManager.getRoleIdList();

        SysMessagePO po = mapper.getByUser(
                id,
                userVO.getId(),
                roleIdList,
                userVO.getDeptId());

        if (po != null) {
            // 添加浏览次数
            messageUserService.update(userVO.getId(), id, false, true);
            return ApiResponse.success(new SysMessageVO(po));
        }
        return ApiResponse.success();
    }

    /**
     * 获取我的消息数量
     *
     * @return ApiResponse
     */
    public ApiResponse getMyMessageCount() {
        SysUserVO userVO = SysUserManager.getCurrent().getUser();

        // 角色ID列表
        List<String> roleIdList = SysUserManager.getRoleIdList();

        Map<String, Object> result = mapper.getCountByUser(
                userVO.getId(),
                roleIdList,
                userVO.getDeptId());
        return ApiResponse.success(result);
    }

    /**
     * 获取我的消息列表
     *
     * @param dto SysMessageDTO
     * @return ApiResponse
     */
    public ApiResponse getMyMessageList(SysMessageDTO dto) {
        SysUserVO userVO = SysUserManager.getCurrent().getUser();

        // 角色ID列表
        List<String> roleIdList = SysUserManager.getRoleIdList();

        // 1. 分页查询
        List<SysMessagePO> list = mapper.getPageByUser(
                dto,
                userVO.getId(),
                roleIdList,
                userVO.getDeptId(),
                dto.getLastId(),
                dto.getPageSize());

        // 2. 获取消息类型名称和发送用户名称
        Map<String, String> typeNameMap = dataDictService.getDictByCode("SYS_MESSAGE_TYPE").stream()
                .collect(
                        HashMap::new,
                        (map, item) ->
                                map.putIfAbsent(item.getValue(), item.getName()),
                        HashMap::putAll
                );

        // 发送用户ID列表
        List<Integer> senderIdList = list.stream()
                .map(SysMessagePO::getSenderId)
                .toList();
        Map<String, String> userNameById = new HashMap<>();

        if (!CollectionUtils.isEmpty(senderIdList)) {
            userNameById = userMapper.selectList(
                    new LambdaQueryWrapper<SysUserPO>()
                            .in(SysUserPO::getId, senderIdList)
            ).stream()
                    .collect(
                            HashMap::new,
                            (map, item) ->
                                    map.putIfAbsent(item.getId(), item.getName()),
                            HashMap::putAll
                    );
        }

        // 3. 组装数据
        List<SysMessageMyMessageVO> result = new ArrayList<>();

        for (SysMessagePO messagePO : list) {
            SysMessageMyMessageVO myMessageVO = BeanUtil.copy(messagePO, SysMessageMyMessageVO.class);
            myMessageVO.setTypeName(typeNameMap.get(messagePO.getType()));
            myMessageVO.setSenderName(userNameById.get(String.valueOf(messagePO.getSenderId())));

            if (myMessageVO.getUserReadCount() == null) {
                myMessageVO.setUserReadCount(0);
            }

            result.add(myMessageVO);
        }
        return ApiResponse.success(result);
    }

    /**
     * 获取单个
     *
     * @param id 数据标识符
     * @return ApiResponse
     */
    public ApiResponse get(String id) {
        SysMessagePO po = mapper.selectOne(
                new LambdaQueryWrapper<SysMessagePO>()
                        .select(
                                SysMessagePO::getId,
                                SysMessagePO::getTitle,
                                SysMessagePO::getContent,
                                SysMessagePO::getType,
                                SysMessagePO::getSenderId,
                                SysMessagePO::getSendTime,
                                SysMessagePO::getStatus,
                                SysMessagePO::getVisibleRange,
                                SysMessagePO::getReadCount
                        )
                        .eq(SysMessagePO::getId, id)
                        .last("limit 1")
        );

        if (po == null) {
            return ApiResponse.success();
        }

        SysMessageVO result = new SysMessageVO(po);

        // 查询消息范围数据
        List<SysMessageRangePO> rangeList = messageRangeMapper.getListByMessageId(id);
        Map<String, List<SysMessageRangeVO>> rangeByType = rangeList.stream()
                .map(SysMessageRangeVO::new)
                .collect(Collectors.groupingBy(
                        SysMessageRangeVO::getReceiveType,
                        Collectors.toList()
                ));
        result.setRangeByType(rangeByType);
        return ApiResponse.success(result);
    }

    /**
     * 获取分页
     *
     * @param dto SysMessageDTO
     * @return ApiResponse
     */
    public ApiResponse getPage(SysMessageDTO dto) {
        // 主表条件构造器
        LambdaQueryWrapper<SysMessagePO> queryWrapper = new LambdaQueryWrapper<SysMessagePO>()
                .select(
                        SysMessagePO::getId,
                        SysMessagePO::getTitle,
                        SysMessagePO::getContent,
                        SysMessagePO::getType,
                        SysMessagePO::getSenderId,
                        SysMessagePO::getSendTime,
                        SysMessagePO::getStatus,
                        SysMessagePO::getVisibleRange,
                        SysMessagePO::getReadCount
                )
                .like(dto.getId() != null, SysMessagePO::getId, dto.getId())
                .like(StringUtils.isNotEmpty(dto.getTitle()), SysMessagePO::getTitle, dto.getTitle())
                .like(StringUtils.isNotEmpty(dto.getType()), SysMessagePO::getType, dto.getType())
                .like(dto.getSenderId() != null, SysMessagePO::getSenderId, dto.getSenderId())
                .between(
                        dto.getSendTimeStart() != null && dto.getSendTimeEnd() != null,
                        SysMessagePO::getSendTime,
                        dto.getSendTimeStart(),
                        // 结束天数加 1
                        dto.getSendTimeEnd() != null ? dto.getSendTimeEnd().plusDays(1) : null)
                .orderBy(true, CommonEnum.Sort.ASC.getCode().equals(dto.getSortOrder()), this.getSortField(dto.getSortColum()));

        // 1. 查询主表
        Page<SysMessagePO> mainPage = mapper.selectPage(new Page<>(dto.getPageNum(), dto.getPageSize()), queryWrapper);
        List<SysMessagePO> mainList = mainPage.getRecords();

        // 2. 获取消息类型名称和发送用户名称
        Map<String, String> typeNameMap = dataDictService.getDictByCode("SYS_MESSAGE_TYPE").stream()
                .collect(
                        HashMap::new,
                        (map, item) ->
                                map.putIfAbsent(item.getValue(), item.getName()),
                        HashMap::putAll
                );

        // 发送用户ID列表
        List<Integer> senderIdList = mainList.stream()
                .map(SysMessagePO::getSenderId)
                .toList();
        Map<String, String> userNameById = new HashMap<>();

        if (!CollectionUtils.isEmpty(senderIdList)) {
            userNameById = userMapper.selectList(
                            new LambdaQueryWrapper<SysUserPO>()
                                    .in(SysUserPO::getId, senderIdList)
                    ).stream()
                    .collect(
                            HashMap::new,
                            (map, item) ->
                                    map.putIfAbsent(item.getId(), item.getName()),
                            HashMap::putAll
                    );
        }

        // 3. 组装数据
        List<SysMessageVO> result = new ArrayList<>();

        for (SysMessagePO messagePO : mainList) {
            SysMessageVO messageVO = BeanUtil.copy(messagePO, SysMessageVO.class);
            messageVO.setTypeName(typeNameMap.get(messagePO.getType()));
            messageVO.setSenderName(userNameById.get(String.valueOf(messagePO.getSenderId())));
            result.add(messageVO);
        }
        return ApiResponse.success(result).count(mainPage.getTotal());
    }

    /**
     * 添加
     *
     * @param dto SysMessageDTO
     * @return ApiResponse
     */
//    @Transactional(rollbackFor = Exception.class)
    public ApiResponse add(SysMessageDTO dto) {
        SysMessagePO po = new SysMessagePO();
        po.setTitle(dto.getTitle());
        po.setContent(dto.getContent());
        po.setType(dto.getType());
        po.setVisibleRange(dto.getVisibleRange());
        po.setSenderId(Integer.parseInt(SysUserManager.getLoginId()));
        po.setSendTime(LocalDateTime.now());
        po.setStatus("6");
        int n = mapper.insert(po);

        if ("1".equals(dto.getVisibleRange())) {
            // 全部用户
            mapper.update(
                    new LambdaUpdateWrapper<SysMessagePO>()
                            .set(SysMessagePO::getStatus, "1")
                            .eq(SysMessagePO::getId, po.getId())
            );
        }

        if ("2".equals(dto.getVisibleRange())) {
            // 指定用户
            messageRangeService.pushMessage(po.getId(), dto.getRangeByType(), "1");
        }
        return n > 0 ? ApiResponse.success(new SysMessageVO(po)) : ApiResponse.error("操作失败");
    }

    /**
     * 修改
     *
     * @param dto SysMessageDTO
     * @return ApiResponse
     */
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse update(SysMessageDTO dto) {
        // 校验请求参数
        if (dto.getId() == null) {
            return ApiResponse.error(ResponseMessage.ID_EMPTY);
        }

        int n = mapper.update(
                // 必须传 PO 才能触发修改时间的自动填充
                new SysMessagePO(),
                new LambdaUpdateWrapper<SysMessagePO>()
                        .set(SysMessagePO::getTitle, dto.getTitle())
                        .set(SysMessagePO::getContent, dto.getContent())
                        .set(SysMessagePO::getType, dto.getType())
                        .set(SysMessagePO::getStatus, dto.getStatus())
                        .set(SysMessagePO::getVisibleRange, dto.getVisibleRange())
                        .eq(SysMessagePO::getId, dto.getId())
        );

        if ("1".equals(dto.getVisibleRange())) {
            // 全部用户
            messageRangeMapper.delete(
                    new LambdaQueryWrapper<SysMessageRangePO>()
                            .eq(SysMessageRangePO::getMessageId, dto.getId())
            );
        }

        if ("2".equals(dto.getVisibleRange())) {
            // 指定用户
            messageRangeService.pushMessage(dto.getId(), dto.getRangeByType(), null);
        }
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
                new LambdaQueryWrapper<SysMessagePO>()
                        .eq(SysMessagePO::getId, id)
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
    private SFunction<SysMessagePO, ?> getSortField(String fieldName) {
        if (StringUtils.isEmpty(fieldName)) {
            return SysMessagePO::getId;
        }
        return switch (fieldName) {
            case "id" -> SysMessagePO::getId;
            // 默认排序字段
            default -> SysMessagePO::getId;
        };
    }
}
