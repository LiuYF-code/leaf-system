package leaf.system.enums;

/**
 * 系统-分布式锁枚举
 *
 * @author LiuYF
 * @since 2026-12-01
 */
public class DistributedLockEnum {
    /**
     * 锁类型
     */
    public enum Type {
        /**
         * 普通可重入锁
         */
        REENTRANT,

        /**
         * 公平锁
         */
        FAIR
    }

    /**
     * 锁失败处理策略
     */
    public enum FailStrategy {

        /**
         * 抛出异常
         */
        THROW,

        /**
         * 不执行目标方法，直接返回 null
         */
        RETURN
    }
}
