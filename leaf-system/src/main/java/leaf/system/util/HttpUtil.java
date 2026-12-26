package leaf.system.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import leaf.system.core.SysLog;
import leaf.system.model.ApiResponse;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.io.IOException;

/**
 * 系统-http工具类
 *
 * @author LiuYF
 */
public class HttpUtil extends ApiResponse {
    /**
     * 响应写入
     *
     * @param status 响应状态码
     * @param content 响应内容
     */
    public static void write(int status, Object content) {
        HttpServletResponse response = response();
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setStatus(status);

        try {
            response.getWriter().println(content);
        } catch (IOException e) {
            SysLog.error("【系统异常-HttpUtil】\n{}", SysLog.getException(e));
        }
    }

    /**
     * 获取 HttpServletRequest 对象
     *
     * @return HttpServletRequest对象
     */
    public static HttpServletRequest request() {
        return ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
    }

    /**
     * 获取 HttpServletRequest 对象
     *
     * @return HttpServletRequest对象
     */
    public static HttpServletResponse response() {
        return ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getResponse();
    }
}
