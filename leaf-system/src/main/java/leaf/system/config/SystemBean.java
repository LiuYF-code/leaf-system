package leaf.system.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import leaf.system.core.SysUserManager;
import org.apache.ibatis.reflection.MetaObject;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.quartz.impl.StdSchedulerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.web.socket.server.standard.ServerEndpointExporter;

import java.time.LocalDateTime;
import java.util.Properties;

/**
 * 系统-系统bean
 *
 * @author LiuYF
 *
 */
@Configuration
public class SystemBean {
    /**
     * 自动扫描并注册使用 @ServerEndpoint 注解的 WebSocket 服务端点
     *
     * @return ServerEndpointExporter
     */
    @Bean
    public ServerEndpointExporter serverEndpointExporter() {
        return new ServerEndpointExporter();
    }

    /**
     * 定时任务调度器
     *
     * @return Scheduler
     */
    @Bean
    public Scheduler scheduler() throws SchedulerException {
        StdSchedulerFactory factory = new StdSchedulerFactory();

        // 简单配置
        Properties props = new Properties();
        props.put("org.quartz.scheduler.instanceName", "DefaultQuartzScheduler");
        props.put("org.quartz.threadPool.threadCount", "5");
        props.put("org.quartz.jobStore.class", "org.quartz.simpl.RAMJobStore");

        factory.initialize(props);
        return factory.getScheduler();
    }

    /**
     * MyBatis Plus 插件配置
     *
     * @return MybatisPlusInterceptor
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        // 开启分页查询
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        //interceptor.addInnerInterceptor(new PaginationInnerInterceptor()); 如果有多数据源可以不配具体类型 否则都建议配上具体的DbType
        return interceptor;
    }

    /**
     * MyBatis Plus 自动填充属性
     *
     * @return MetaObjectHandler
     */
    @Bean
    public MetaObjectHandler mybatisAutoFillMetaObjectHandler() {
        return new MetaObjectHandler() {
            @Override
            public void insertFill(MetaObject metaObject) {
                // 当前时间
                LocalDateTime currentTime = LocalDateTime.now();
                // 当前用户id
                String backendLoginId = SysUserManager.getLoginId();

                this.fillStrategy(metaObject, "lsCreateTime", currentTime);
                this.fillStrategy(metaObject, "lsCreateBy", backendLoginId);
                this.fillStrategy(metaObject, "lsUpdateTime", currentTime);
                this.fillStrategy(metaObject, "lsUpdateBy", backendLoginId);
            }

            @Override
            public void updateFill(MetaObject metaObject) {
                // 当前时间
                LocalDateTime currentTime = LocalDateTime.now();
                // 当前用户id
                String backendLoginId = SysUserManager.getLoginId();

                this.fillStrategy(metaObject, "lsUpdateTime", currentTime);
                this.fillStrategy(metaObject, "lsUpdateBy", backendLoginId);
            }
        };
    }

    /**
     * RedisTemplate 配置
     *
     * @param factory RedisConnectionFactory
     * @return RedisTemplate<String, Object>
     */
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);
        // Key 使用 String 序列化
        template.setKeySerializer(new StringRedisSerializer());
        template.setHashKeySerializer(new StringRedisSerializer());
        // Value 使用 Jackson JSON 序列化，便于跨语言和可读性
        GenericJackson2JsonRedisSerializer jsonSerializer = new GenericJackson2JsonRedisSerializer();
        template.setValueSerializer(jsonSerializer);
        template.setHashValueSerializer(jsonSerializer);
        template.afterPropertiesSet();
        return template;
    }
}
