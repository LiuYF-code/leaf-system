package leaf.system.core;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;

/**
 * 系统-日志
 *
 * @author LiuYF
 */
@Slf4j
public class SysLog {

    /**
     * 日志等级枚举
     */
    @Getter
    public enum Level {

        /**
         * 最低等级的，用于打开所有日志记录
         */
        ALL("ALL"),

        /**
         * designates finer-grained informational events than the DEBUG.Since:1.2.12，很低的日志级别，一般不会使用
         */
        TRACE("TRACE"),

        /**
         * 指出细粒度信息事件对调试应用程序是非常有帮助的，主要用于开发过程中打印一些运行信息
         */
        DEBUG("DEBUG"),

        /**
         * 消息在粗粒度级别上突出强调应用程序的运行过程。打印一些你感兴趣的或者重要的信息，这个可以用于生产环境中输出程序运行的一些重要信息，但是不能滥用，避免打印过多的日志
         */
        INFO("INFO"),

        /**
         * 表明会出现潜在错误的情形，有些信息不是错误信息
         */
        WARN("WARN"),

        /**
         * 指出虽然发生错误事件，但仍然不影响系统的继续运行
         */
        ERROR("ERROR"),

        /**
         * 指出每个严重的错误事件将会导致应用程序的退出。这个级别比较高了
         */
        FATAL("FATAL"),

        /**
         * 最高等级的，用于关闭所有日志记录
         */
        OFF("OFF");

        /**
         * 状态码
         */
        private final String code;

        Level(String code) {
            this.code = code;
        }

        /**
         * 根据编码获取枚举
         * @param code 状态码
         * @return 枚举对象
         */
        public static SysLog.Level getByCode(String code) {
            for (SysLog.Level value : values()) {
                if (value.getCode().equals(code)) {
                    return value;
                }
            }
            return null;
        }

        /**
         * 判断 code 是否相等
         */
        public boolean eq(String code) {
            return this.code.equals(code);
        }
    }

    /**
     * 日志路径
     */
    public static String logPath = System.getProperty("user.dir");

    /**
     * app 日志
     *
     * @param content 内容
     * @param params 参数
     */
    public static void app(String content, Object ... params) {
        write("app", content, params);
    }

    /**
     * info 日志
     *
     * @param content 内容
     * @param params 参数
     */
    public static void info(String content, Object ... params) {
        write("info", content, params);
    }

    /**
     * error 日志
     *
     * @param content 内容
     * @param params 参数
     */
    public static void error(String content, Object ... params) {
        write(Level.ERROR, "error", content, params);
    }

    /**
     * error 日志
     *
     * @param e Exception
     */
    public static void error(Exception e) {
        write(Level.ERROR, "error", getException(e));
    }

    /**
     * 写入日志
     *
     * @param fileName 文件名称
     * @param content 内容
     * @param params 参数
     */
    public static void write(String fileName, String content, Object ... params) {
        write(Level.INFO, fileName, content, params);
    }

    /**
     * 写入日志
     *
     * @param level 日志等级
     * @param fileName 文件名称
     * @param content 内容
     * @param params 参数
     */
    public static void write(Level level, String fileName, String content, Object ... params) {
        // 设置文件名变量
        String old = MDC.get("LOG_FILE_NAME");
        MDC.put("LOG_FILE_NAME", fileName);
        try {
            switch (level) {
                case TRACE -> log.trace(content, params);
                case DEBUG -> log.debug(content, params);
                case INFO -> log.info(content, params);
                case WARN -> log.warn(content, params);
                case ERROR -> log.error(content, params);
                default -> log.info(content, params);
            }
        } finally {
            // 用完清理，避免污染后续日志
            if (old == null) {
                MDC.remove("LOG_FILE_NAME");
            } else {
                MDC.put("LOG_FILE_NAME", old);
            }
        }
    }

    /**
     * 获取异常
     *
     * @param e Exception
     * @return 格式化后的日志字符串
     */
    public static String getException(Exception e) {
        return "ErrorMsg:"+e.getMessage()+"\n------\n" +
                getExceptionSource(e);
    }

    /**
     * 获取异常来源
     *
     * @param e Exception
     * @return 异常来源
     */
    private static String getExceptionSource(Exception e) {
        StringBuilder source = new StringBuilder();
        Throwable cause = e;
        StackTraceElement[] stackTrace = cause.getStackTrace();

        for (StackTraceElement element : stackTrace) {
            String className = element.getClassName();

//            if (className.startsWith("com.mysql") || className.contains("com.alibaba")  || className.contains("jdk.") || className.startsWith("java.")  || className.contains("javax.")
//                    || className.contains("org.springframework") || className.contains("org.apache") || className.contains("sun.")) {
//                continue;
//            }

            source.append(className).append(".").append(element.getMethodName()).append("(").append(element.getFileName()).append(":").append(element.getLineNumber()).append(")\n");
        }

        return source.toString();
    }
}
