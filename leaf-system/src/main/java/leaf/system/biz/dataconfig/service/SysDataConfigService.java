package leaf.system.biz.dataconfig.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import leaf.system.annotate.DistributedLock;
import leaf.system.biz.dataconfig.domain.po.SysDataConfigPO;
import leaf.system.biz.dataconfig.domain.vo.SysDataConfigVO;
import leaf.system.biz.dataconfig.mapper.SysDataConfigMapper;
import leaf.system.core.SysUserManager;
import leaf.system.enums.DistributedLockEnum;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 系统-数据配置模块 服务类
 *
 * @author LiuYF
 * @since 2026-09-10
 */
@Service
public class SysDataConfigService {
    @Autowired
    private SysDataConfigMapper mapper;

    /**
     * 获取单个数据配置
     *
     * @param key 键
     * @return SysDataConfigVO
     */
    public SysDataConfigVO getDataConfig(String key) {
        if (StringUtils.isBlank(key)) {
            return null;
        }

        SysDataConfigPO sysDataConfigPO = mapper.selectOne(
                new LambdaQueryWrapper<SysDataConfigPO>()
                        .select(
                                SysDataConfigPO::getConfigKey,
                                SysDataConfigPO::getValue,
                                SysDataConfigPO::getMemo
                        )
                        .eq(SysDataConfigPO::getConfigKey, key)
                        .last("limit 1")
        );

        if (sysDataConfigPO == null) {
            return null;
        }

        return new SysDataConfigVO(sysDataConfigPO);
    }

    /**
     * 保存数据配置
     *
     * @param key 键
     * @param value 值
     * @param memo 备注
     * @return boolean
     */
    @DistributedLock(
            name = "ls-config-saveDataConfig",
            key = "#key",
            waitTime = 30,
            failStrategy = DistributedLockEnum.FailStrategy.RETURN
    )
    public boolean saveDataConfig(
            String key,
            String value,
            String memo
    ) {
        if (StringUtils.isBlank(key)) {
            return false;
        }

        // 查询该配置是否存在
        SysDataConfigVO dataConfig = this.getDataConfig(key);

        if (dataConfig == null)
        // 添加数据配置
        {
            SysDataConfigPO sysDataConfigPO = new SysDataConfigPO();
            sysDataConfigPO.setConfigKey(key);
            sysDataConfigPO.setValue(value);
            sysDataConfigPO.setMemo(memo);
            mapper.insert(sysDataConfigPO);
        } else
        // 修改数据配置
        {
            mapper.update(
                    new LambdaUpdateWrapper<SysDataConfigPO>()
                            .set(SysDataConfigPO::getValue, value)
                            .set(SysDataConfigPO::getMemo, memo)
                            .set(SysDataConfigPO::getLsUpdateTime, LocalDateTime.now())
                            .set(SysDataConfigPO::getLsUpdateBy, SysUserManager.getLoginId())
                            .eq(SysDataConfigPO::getConfigKey, key)
            );
        }
        return true;
    }

    /**
     * 删除数据配置
     *
     * @param key 键
     * @return 影响行数
     */
    public int deleteDataConfig(String key) {
        return mapper.delete(
                new LambdaUpdateWrapper<SysDataConfigPO>()
                        .eq(SysDataConfigPO::getConfigKey, key)
        );
    }
}
