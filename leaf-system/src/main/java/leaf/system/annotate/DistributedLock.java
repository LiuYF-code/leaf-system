package leaf.system.annotate;

import leaf.system.enums.DistributedLockEnum;

import java.lang.annotation.*;
import java.util.concurrent.TimeUnit;

/**
 * 分布式锁注解
 * 支持通过 Spring AOP 对方法进行分布式加锁
 *
 * @author LiuYF
 * @since 2026-12-01
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface DistributedLock {
    /**
     * 锁名称
     */
    String name();

    /**
     * 锁 Key，支持 SpEL 表达式
     * 示例：
     * #userId
     * #user.id
     * #p0
     * #root.args[0]
     */
    String key() default "";

    /**
     * 锁类型
     */
    DistributedLockEnum.Type lockType() default DistributedLockEnum.Type.REENTRANT;

    /**
     * 等待获取锁的时间(即最长阻塞时间)
     * 默认 0，表示不等待
     */
    long waitTime() default 0;

    /**
     * 持锁时间
     * 默认 -1，表示启用 Redisson Watchdog 自动续期
     */
    long leaseTime() default -1;

    /**
     * 时间单位
     */
    TimeUnit timeUnit() default TimeUnit.SECONDS;

    /**
     * 获取锁失败处理策略
     */
    DistributedLockEnum.FailStrategy failStrategy() default DistributedLockEnum.FailStrategy.THROW;

    /**
     * 失败信息
     */
    String msg() default "请求失败，重复提交";
}
