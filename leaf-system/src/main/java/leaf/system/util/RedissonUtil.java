package leaf.system.util;

import leaf.system.core.SysLog;
import leaf.system.enums.DistributedLockEnum;
import leaf.system.exception.DistributedLockException;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RBucket;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.redisson.client.codec.StringCodec;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * 系统-Redisson工具类
 *
 * @author LiuYF
 * @since 2026-12-01
 */
@Component
@RequiredArgsConstructor
public class RedissonUtil {
    /**
     * key
     */
    private static final String KEY = "system:distributedLock";

    /**
     * 系统环境
     */
    private final Environment environment;

    /**
     * Redisson
     */
    private final RedissonClient redissonClient;

    /**
     * 获取锁
     *
     * @param key key
     * @return RLock
     */
    public RLock getLock(String key) {
        return getLock(key, DistributedLockEnum.Type.REENTRANT, 0, -1, TimeUnit.SECONDS);
    }

    /**
     * 获取锁
     *
     * @param key key
     * @param waitTime 等待时间
     * @param leaseTime 持有时间
     * @return RLock
     */
    public RLock getLock(String key, long waitTime, long leaseTime) {
        return getLock(key, DistributedLockEnum.Type.REENTRANT, waitTime, leaseTime, TimeUnit.SECONDS);
    }

    /**
     * 获取锁
     *
     * @param key key
     * @param waitTime 等待时间
     * @param leaseTime 持有时间
     * @param timeUnit 时间单位
     * @return RLock
     */
    public RLock getLock(String key, long waitTime, long leaseTime, TimeUnit timeUnit) {
        return getLock(key, DistributedLockEnum.Type.REENTRANT, waitTime, leaseTime, timeUnit);
    }

    /**
     * 获取锁
     *
     * @param key key
     * @param lockType 锁类型
     * @param waitTime 等待时间
     * @param leaseTime 持有时间
     * @param timeUnit 时间单位
     * @return RLock
     */
    public RLock getLock(String key, DistributedLockEnum.Type lockType, long waitTime, long leaseTime, TimeUnit timeUnit) {
        String lockName = this.getLockName(key);
        RLock lock = switch (lockType) {
            case FAIR -> redissonClient.getFairLock(lockName);
            case REENTRANT -> redissonClient.getLock(lockName);
        };

        if (waitTime < 0) {
            throw new IllegalArgumentException("【系统-分布式锁】waitTime 不能小于 0");
        }

        if (leaseTime == 0 || leaseTime < -1) {
            throw new IllegalArgumentException("【系统-分布式锁】leaseTime 必须为 -1 或大于 0");
        }

        // 尝试加锁，最多等待waitTime，上锁以后leaseTime自动解锁
        boolean locked = false;

        try {
            if (leaseTime == -1)
            // Watchdog 自动续期
            {
                locked = lock.tryLock(waitTime, timeUnit);
            } else
            // 固定租约时间
            {
                locked = lock.tryLock(waitTime, leaseTime, timeUnit);
            }

            // 加锁成功
            if (locked) {
                return lock;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new DistributedLockException("【系统-分布式锁】等待分布式锁时线程被中断, 锁名称: " + lockName, e);
        } catch (Exception e) {
            throw new DistributedLockException("【系统-分布式锁】获取分布式锁失败, 锁名称: " + lockName, e);
        }
        return null;
    }

    /**
     * 释放锁
     *
     * @param lock RLock
     */
    public void unlock(RLock lock) {
        if (lock != null && lock.isHeldByCurrentThread()) {
            try {
                lock.unlock();
            } catch (IllegalMonitorStateException e) {
                SysLog.error("【系统-分布式锁】 锁已失效或提前过期, 锁名称: {}", Thread.currentThread().getName());
            } catch (Exception e) {
                SysLog.error("【系统-分布式锁】释放锁失败\n{}", SysLog.getException(e));
            }
        }
    }

    /**
     * 检查锁是否存在
     *
     * @param key key
     * @return boolean
     */
    public boolean exists(String key) {
        String lockName = this.getLockName(key);

        try {
            RBucket<String> bucket = redissonClient.getBucket(lockName, StringCodec.INSTANCE);
            return bucket.isExists();
        } catch (Exception e) {
            SysLog.error("【系统-分布式锁】 检查锁是否存在失败, key: {}\n{}", lockName, SysLog.getException(e));
            return false;
        }
    }

    /**
     * 删除锁
     *
     * @param key key
     * @return boolean
     */
    public boolean delete(String key) {
        String lockName = this.getLockName(key);

        try {
            RBucket<String> bucket = redissonClient.getBucket(lockName, StringCodec.INSTANCE);
            return bucket.delete();
        } catch (Exception e) {
            SysLog.error("【系统-分布式锁】 删除锁失败, key: {}\n{}", lockName, SysLog.getException(e));
            return false;
        }
    }

    /**
     * 获取锁名
     *
     * @param key key
     * @return 锁名
     */
    private String getLockName(String key) {
        return environment.getProperty("leaf.systemCode", "ls") +
                ":" +
                KEY +
                ":" +
                key;
    }
}
