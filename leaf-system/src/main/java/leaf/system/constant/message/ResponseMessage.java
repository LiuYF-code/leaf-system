package leaf.system.constant.message;

/**
 * 通用响应消息常量
 *
 * @author LiuYF
 */
public class ResponseMessage {
    private ResponseMessage() {
        // 私有构造函数，防止实例化
    }

    // 成功类消息
    public static final String SUCCESS = "操作成功";

    // 失败类消息
    public static final String FAILURE = "操作失败";

    // 系统级消息
    public static final String SYSTEM_ERROR = "系统错误";
    public static final String PARAM_ERROR = "参数错误";
    public static final String REQUEST_TIMEOUT = "请求超时";
    public static final String NOT_PERMISSION = "没有权限";
    public static final String NOT_LOGIN = "用户未登录";
    public static final String ID_EMPTY = "数据标识不能为空";
    public static final String DATA_NOT_EXIST = "数据不存在";
    public static final String FAILURE_COUNT = "获取数据条数失败";
    public static final String NOT_PERMISSION_OPERATION_USER = "没有权限操作该用户";
}
