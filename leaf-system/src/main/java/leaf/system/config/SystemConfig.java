package leaf.system.config;

import jakarta.annotation.PostConstruct;
import leaf.system.util.MailUtil;
import leaf.system.annotate.EnableMail;
import leaf.system.biz.timedtask.service.SysTimedTaskService;
import leaf.system.core.SysLog;
import org.quartz.SchedulerException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

/**
 * 系统-系统配置
 *
 * @author LiuYF
 */
@Configuration
public class SystemConfig {
    /**
     * application配置文件参数
     */
    @Autowired
    private Environment environment;

//    @Autowired
//    private DataSource dataSource;

    @Autowired
    private SysTimedTaskService timedTaskService;

    // ✅ 安全地推断主类
    public final static Class<?> MainClass = mainApplicationClass();

    /**
     * 程序启动后最先执行的方法
     */
    @PostConstruct
    public void init() {
        // 主类检测
        if (MainClass != null) {
            SysLog.app("【系统配置-init】 主类检测：{}", MainClass.getName());
        } else {
            SysLog.error("【系统配置-init】 未检测到主类，可能在特殊运行环境下");
        }

        // 初始化定时任务
        try {
            timedTaskService.init();
        } catch (SchedulerException e) {
            throw new RuntimeException(e);
        }

        // 配置日志路径
        SysLog.logPath = System.getProperty("user.dir") + environment.getProperty("leaf.resource");
        System.out.println("driver:" + environment.getProperty("spring.datasource.driver-class-name"));

        // 检查启动类是否有EnableMail注解
        if (MainClass.isAnnotationPresent(EnableMail.class)) {
            MailUtil.config(
                    environment.getProperty("spring.mail.host"),
                    environment.getProperty("spring.mail.port"),
                    environment.getProperty("spring.mail.username"),
                    environment.getProperty("spring.mail.password")
            );
            SysLog.app("【系统配置-init】 Mail配置");
        }
    }

    private static Class<?> mainApplicationClass() {
        try {
            StackTraceElement[] stackTrace = new RuntimeException().getStackTrace();
            for (StackTraceElement element : stackTrace) {
                if ("main".equals(element.getMethodName())) {
                    return Class.forName(element.getClassName());
                }
            }
        } catch (ClassNotFoundException ex) {
            // ignore
        }
        return null;
    }
}
