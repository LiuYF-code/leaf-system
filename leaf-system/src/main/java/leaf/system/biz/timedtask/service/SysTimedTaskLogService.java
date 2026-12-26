package leaf.system.biz.timedtask.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import leaf.system.constant.message.ResponseMessage;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import leaf.system.enums.CommonEnum;
import leaf.system.model.ApiResponse;
import leaf.system.biz.timedtask.domain.dto.SysTimedTaskLogDTO;
import leaf.system.biz.timedtask.domain.vo.SysTimedTaskLogVO;
import leaf.system.biz.timedtask.domain.po.SysTimedTaskLogPO;
import leaf.system.biz.timedtask.mapper.SysTimedTaskLogMapper;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 系统-定时任务日志模块 服务类
 *
 * @author LiuYF
 * @since 2026-11-24
 */
@Service
public class SysTimedTaskLogService {
    @Autowired
    private SysTimedTaskLogMapper mapper;

    /**
     * 获取单个
     *
     * @param id 数据标识符
     * @return ApiResponse
     */
    public ApiResponse get(String id) {
        SysTimedTaskLogPO po = mapper.selectOne(
                new LambdaQueryWrapper<SysTimedTaskLogPO>()
                        .select(
                                SysTimedTaskLogPO::getId,
                                SysTimedTaskLogPO::getTimedTaskId,
                                SysTimedTaskLogPO::getMethodPath,
                                SysTimedTaskLogPO::getStartTime,
                                SysTimedTaskLogPO::getEndTime,
                                SysTimedTaskLogPO::getTime,
                                SysTimedTaskLogPO::getStatus,
                                SysTimedTaskLogPO::getType,
                                SysTimedTaskLogPO::getResult
                        )
                        .eq(SysTimedTaskLogPO::getId, id)
                        .last("limit 1")
        );
        return ApiResponse.success(new SysTimedTaskLogVO(po));
    }

    /**
     * 获取分页
     *
     * @param dto SysTimedTaskLogDTO
     * @return ApiResponse
     */
    public ApiResponse getPage(SysTimedTaskLogDTO dto) {
        // 主表条件构造器
        LambdaQueryWrapper<SysTimedTaskLogPO> queryWrapper = new LambdaQueryWrapper<SysTimedTaskLogPO>()
                .select(
                        SysTimedTaskLogPO::getId,
                        SysTimedTaskLogPO::getTimedTaskId,
                        SysTimedTaskLogPO::getMethodPath,
                        SysTimedTaskLogPO::getStartTime,
                        SysTimedTaskLogPO::getEndTime,
                        SysTimedTaskLogPO::getTime,
                        SysTimedTaskLogPO::getStatus,
                        SysTimedTaskLogPO::getType,
                        SysTimedTaskLogPO::getResult
                )
                .eq(dto.getTimedTaskId() != null, SysTimedTaskLogPO::getTimedTaskId, dto.getTimedTaskId())
                .like(StringUtils.isNotEmpty(dto.getMethodPath()), SysTimedTaskLogPO::getMethodPath, dto.getMethodPath())
                .like(StringUtils.isNotEmpty(dto.getStatus()), SysTimedTaskLogPO::getStatus, dto.getStatus())
                .like(StringUtils.isNotEmpty(dto.getType()), SysTimedTaskLogPO::getType, dto.getType())
                .like(StringUtils.isNotEmpty(dto.getResult()), SysTimedTaskLogPO::getResult, dto.getResult())
                .between(
                        dto.getStartTimeStart() != null && dto.getStartTimeEnd() != null,
                        SysTimedTaskLogPO::getStartTime,
                        dto.getStartTimeStart(),
                        // 结束天数加 1
                        dto.getStartTimeEnd() != null ? dto.getStartTimeEnd().plusDays(1) : null)
                .between(
                        dto.getEndTimeStart() != null && dto.getEndTimeEnd() != null,
                        SysTimedTaskLogPO::getEndTime,
                        dto.getEndTimeStart(),
                        // 结束天数加 1
                        dto.getEndTimeEnd() != null ? dto.getEndTimeEnd().plusDays(1) : null)
                .orderBy(true, CommonEnum.Sort.ASC.getCode().equals(dto.getSortOrder()), this.getSortField(dto.getSortColum()));

        // 查询主表
        Page<SysTimedTaskLogPO> mainPage = mapper.selectPage(new Page<>(dto.getPageNum(), dto.getPageSize()), queryWrapper);
        List<SysTimedTaskLogVO> mainList = mainPage.getRecords().stream()
                .map(SysTimedTaskLogVO::new)
                .collect(Collectors.toList());

        return ApiResponse.success(mainList).count(mainPage.getTotal());
    }

    /**
     * 批量删除
     *
     * @param ids ids 数据标识符
     * @return ApiResponse
     */
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse batchDelete(List<String> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            return ApiResponse.error(ResponseMessage.ID_EMPTY);
        }

        int n = mapper.delete(
                new LambdaQueryWrapper<SysTimedTaskLogPO>()
                        .in(SysTimedTaskLogPO::getId, ids)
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
    private SFunction<SysTimedTaskLogPO, ?> getSortField(String fieldName) {
        if (StringUtils.isEmpty(fieldName)) {
            return SysTimedTaskLogPO::getId;
        }
        return switch (fieldName) {
            case "id" -> SysTimedTaskLogPO::getId;
            case "timedTaskId" -> SysTimedTaskLogPO::getTimedTaskId;
            case "methodPath" -> SysTimedTaskLogPO::getMethodPath;
            case "startTime" -> SysTimedTaskLogPO::getStartTime;
            case "endTime" -> SysTimedTaskLogPO::getEndTime;
            case "time" -> SysTimedTaskLogPO::getTime;
            case "status" -> SysTimedTaskLogPO::getStatus;
            case "type" -> SysTimedTaskLogPO::getType;
            // 默认排序字段
            default -> SysTimedTaskLogPO::getId;
        };
    }
}
