package leaf.system.biz.message.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import leaf.system.biz.message.domain.po.SysMessagePO;
import leaf.system.biz.message.domain.po.SysMessageRangePO;
import leaf.system.biz.message.domain.vo.SysMessageRangeVO;
import leaf.system.biz.message.mapper.SysMessageMapper;
import leaf.system.biz.message.mapper.SysMessageRangeMapper;
import leaf.system.util.base.ListUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 系统-消息-范围模块 服务类
 *
 * @author LiuYF
 * @since 2026-12-10
 */
@Service
public class SysMessageRangeService extends ServiceImpl<SysMessageRangeMapper, SysMessageRangePO> {
    @Autowired
    private SysMessageRangeMapper mapper;
    @Autowired
    private SysMessageMapper messageMapper;

    /**
     * 推送消息
     *
     * @param messageId 消息ID
     * @param getRangeByType 接收范围分组
     * @param status 消息状态(不为空则修改状态)
     */
    @Async
    @Transactional(rollbackFor = Exception.class)
    public void pushMessage(
            long messageId,
            Map<String, List<SysMessageRangeVO>> getRangeByType,
            String status) {

        if (getRangeByType == null) {
            getRangeByType = new HashMap<>();
        }

        // receiveIdGroupByType 转 SysMessageRangePO列表
        List<SysMessageRangePO> newPOList = new ArrayList<>();
        getRangeByType.forEach((type, idList) -> {
            idList.forEach(item -> {
                SysMessageRangePO po = new SysMessageRangePO();
                po.setMessageId(messageId);
                po.setReceiveType(type);
                po.setReceiveId(item.getReceiveId());
                newPOList.add(po);
            });
        });

        // 批处理大小
        int batchSize = 1000;

        // 1. 查询原来数据
        List<SysMessageRangePO> oldPOList = mapper.selectList(
                new LambdaQueryWrapper<SysMessageRangePO>()
                        .select(
                                SysMessageRangePO::getId,
                                SysMessageRangePO::getReceiveType,
                                SysMessageRangePO::getReceiveId)
                        .eq(SysMessageRangePO::getMessageId, messageId));

        // 2. 分理出添加和删除的数据
        ListUtil.compare(
                oldPOList,
                newPOList,
                item -> item.getReceiveType() + "-" + item.getReceiveId(),
                addList -> {
                    // 推送消息
                    for (int i = 0; i < addList.size(); i += batchSize) {
                        List<SysMessageRangePO> batchPOList = addList.subList(i, Math.min(i + batchSize, addList.size()));
                        saveBatch(batchPOList);
                    }
                },
                null,
                delList -> {
                    // 删除推送
                    for (int i = 0; i < delList.size(); i += batchSize) {
                        List<SysMessageRangePO> batchPOList = delList.subList(i, Math.min(i + batchSize, delList.size()));
                        List<String> idList = batchPOList.stream().map(SysMessageRangePO::getId).toList();

                        if (!CollectionUtils.isEmpty(idList)) {
                            mapper.delete(
                                    new LambdaQueryWrapper<SysMessageRangePO>()
                                            .in(SysMessageRangePO::getId, idList)
                            );
                        }
                    }
                }
        );

        if (status != null) {
            messageMapper.update(
                    new LambdaUpdateWrapper<SysMessagePO>()
                            .set(SysMessagePO::getStatus, status)
                            .eq(SysMessagePO::getId, messageId)
            );
        }
    }
}
