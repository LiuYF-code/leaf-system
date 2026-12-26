package leaf.system.aop;

import leaf.system.annotate.DistributedLock;
import leaf.system.core.SysLog;
import leaf.system.enums.DistributedLockEnum;
import leaf.system.exception.DistributedLockException;
import leaf.system.model.ApiResponse;
import leaf.system.util.RedissonUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.redisson.api.RLock;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

/**
 * 系统-分布式锁 AOP 切面
 *
 * @author LiuYF
 * @since 2026-12-01
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class DistributedLockAOP {
    /**
     * SpEL 解析器
     */
    private final SpelExpressionParser parser = new SpelExpressionParser();

    /**
     * 方法参数名称解析器
     */
    private final DefaultParameterNameDiscoverer nameDiscoverer = new DefaultParameterNameDiscoverer();

    private final RedissonUtil redissonUtil;

    /**
     * 分布式锁切入点
     *
     * @param joinPoint 切入点
     * @param annotation 分布式锁注解
     * @return 返回值
     */
    @Around("@annotation(annotation)")
    public Object around(ProceedingJoinPoint joinPoint, DistributedLock annotation) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();

        // 获取锁名称
        String lockName = getLockName(joinPoint, method, annotation);

        // 获取 Redisson 锁对象
        RLock lock = redissonUtil.getLock(lockName, annotation.lockType(), annotation.waitTime(), annotation.leaseTime(), annotation.timeUnit());

        try {
            if (lock == null) {
                SysLog.error("【系统-分布式锁】 获取分布式锁失败，lockName: {}", lockName);

                if (annotation.failStrategy() == DistributedLockEnum.FailStrategy.RETURN) {
                    // 根据方法返回值类型返回对应结果
                    if (ApiResponse.class.isAssignableFrom(method.getReturnType())) {
                        return ApiResponse.error(annotation.msg());
                    }
                    return null;
                }
                throw new DistributedLockException("获取分布式锁失败, 锁名称: " + lockName);
            }

            // 执行业务方法
            return joinPoint.proceed();
        } finally {
            redissonUtil.unlock(lock);
        }
    }

    /**
     * 获取锁名称
     *
     * @param joinPoint ProceedingJoinPoint
     * @param method Method
     * @param annotation DistributedLock
     * @return 锁名称
     */
    private String getLockName(ProceedingJoinPoint joinPoint, Method method, DistributedLock annotation) {
        StringBuilder lockName = new StringBuilder(annotation.name());
        String keyExpression = annotation.key();

        if (keyExpression != null && !keyExpression.isBlank()) {
            Object key = this.parseSpel(
                    keyExpression,
                    method,
                    joinPoint.getArgs(),
                    joinPoint.getTarget()
            );

            if (key == null) {
                throw new DistributedLockException("【系统-分布式锁】分布式锁 Key 解析结果不能为空：" + keyExpression);
            }
            lockName.append(":").append(key);
        }
        return lockName.toString();
    }

    /**
     * 解析 SpEL 表达式
     *
     * @param expression SpEL 表达式
     * @param method Method
     * @param args args
     * @param target target
     * @return 解析后的值
     */
    private Object parseSpel(String expression, Method method, Object[] args, Object target) {
        EvaluationContext context = new StandardEvaluationContext(target);
        String[] parameterNames = nameDiscoverer.getParameterNames(method);

        if (parameterNames != null) {
            for (int i = 0; i < parameterNames.length; i++) {
                context.setVariable(parameterNames[i], args[i]);
            }
        }

        // 同时支持 #p0、#a0、#root.args[0]
        for (int i = 0; i < args.length; i++) {
            context.setVariable("p" + i, args[i]);
            context.setVariable("a" + i, args[i]);
        }
        return parser.parseExpression(expression).getValue(context);
    }
}
