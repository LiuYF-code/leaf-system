package leaf.system.biz.message.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import leaf.system.annotate.DistributedLock;
import leaf.system.biz.message.domain.po.SysMessagePO;
import leaf.system.biz.message.domain.po.SysMessageRangePO;
import leaf.system.biz.message.domain.po.SysMessageUserPO;
import leaf.system.biz.message.mapper.SysMessageMapper;
import leaf.system.biz.message.mapper.SysMessageRangeMapper;
import leaf.system.biz.message.mapper.SysMessageUserMapper;
import leaf.system.enums.CommonEnum;
import leaf.system.enums.DistributedLockEnum;
import leaf.system.model.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 系统-消息-用户模块 服务类
 *
 * @author LiuYF
 * @since 2026-12-19
 */
@Service
public class SysMessageUserService extends ServiceImpl<SysMessageRangeMapper, SysMessageRangePO> {
    @Autowired
    private SysMessageUserMapper mapper;
    @Autowired
    private SysMessageMapper messageMapper;

    /**
     * 修改消息用户
     *
     * @param delete 删除
     * @param addReadCount 增加浏览数量
     */
    @DistributedLock(
            name = "ls-messageUser-update",
            key = "#userId + '-' + #messageId",
            waitTime = 30,
            failStrategy = DistributedLockEnum.FailStrategy.RETURN
    )
    @Transactional(rollbackFor = Exception.class)
    public void update(String userId, String messageId, boolean delete, boolean addReadCount) {
        if (!delete && !addReadCount) {
            return;
        }

        Long lMessageId;
        Integer iUserId;

        try {
            lMessageId = Long.parseLong(messageId);
            iUserId = Integer.parseInt(userId);
        } catch (Exception e) {
            return;
        }

        if (addReadCount) {
            // 添加总浏览次数
            messageMapper.update(
                    new LambdaUpdateWrapper<SysMessagePO>()
                            .setSql("read_count = read_count + 1")
                            .eq(SysMessagePO::getId, lMessageId)
            );
        }

        // 查询消息用户数据
        SysMessageUserPO messageUserPO = mapper.selectOne(
                new LambdaQueryWrapper<SysMessageUserPO>()
                        .eq(SysMessageUserPO::getMessageId, lMessageId)
                        .eq(SysMessageUserPO::getUserId, iUserId)
                        .last("limit 1")
        );
        LocalDateTime now = LocalDateTime.now();

        if (messageUserPO == null) {
            // 不存在则添加
            messageUserPO = new SysMessageUserPO();
            messageUserPO.setMessageId(lMessageId);
            messageUserPO.setUserId(iUserId);
            messageUserPO.setCreateTime(now);
            messageUserPO.setUpdateTime(now);

            if (delete) {
                messageUserPO.setDeleted(CommonEnum.YesNo.YES.getCode());
            } else {
                messageUserPO.setDeleted(CommonEnum.YesNo.NO.getCode());
            }

            if (addReadCount) {
                messageUserPO.setReadCount(1);
            } else {
                messageUserPO.setReadCount(0);
            }

            mapper.insert(messageUserPO);
        } else {
            // 存在则更新
            mapper.update(
                    new LambdaUpdateWrapper<SysMessageUserPO>()
                            .set(delete, SysMessageUserPO::getDeleted, CommonEnum.YesNo.YES.getCode())
                            .setSql(addReadCount, "read_count = read_count + 1")
                            .eq(SysMessageUserPO::getMessageId, lMessageId)
                            .eq(SysMessageUserPO::getUserId, iUserId)
            );
        }
    }
}
