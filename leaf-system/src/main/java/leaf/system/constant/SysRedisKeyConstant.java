package leaf.system.constant;

/**
 * redis key常量
 *
 * @author LiuYF
 * @since 2026-12-03
 */
public class SysRedisKeyConstant {
    /**
     * token key
     */
    public static final String REDIS_AUTH_TOKEN_KEY = "system:auth:token";

    /**
     * 验证码 key
     */
    public static final String REDIS_VALID_CODE_KEY = "system:validateCode";

    /**
     * 系统配置 key
     */
    public static final String REDIS_SYS_CONFIG_KEY = "system:sys_config";

    /**
     * 数据字典 key
     */
    public static final String REDIS_SYS_DATA_DICT_KEY = "system:sys_data_dict";
}
