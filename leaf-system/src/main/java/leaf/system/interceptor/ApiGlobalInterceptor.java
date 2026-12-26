package leaf.system.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import leaf.system.biz.auth.service.SysAuthService;
import leaf.system.biz.user.domain.vo.SysUserVO;
import leaf.system.util.Clazz;
import leaf.system.constant.message.ResponseMessage;
import leaf.system.annotate.ApiInterceptor;
import leaf.system.util.HttpUtil;
import leaf.system.model.ApiResponse;
import leaf.system.core.SysUserManager;
import leaf.system.annotate.LoginToken;
import leaf.system.model.LSCurrentUser;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 系统-接口全局拦截器
 *
 * @author LiuYF
 */
@Component
public class ApiGlobalInterceptor implements HandlerInterceptor {
    @Autowired
    private SysAuthService authService;

    // preHandle方法：此方法会在进入controller之前执行，返回Boolean值决定是否执行后续操作
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        SysUserVO backendUser = authService.getUserIdByToken();

        // 设置登录用户
        LSCurrentUser currentUser = new LSCurrentUser(backendUser);
        SysUserManager.setCurrent(currentUser);

        if(handler instanceof HandlerMethod handlerMethod) {
            // 获取方法上面的 @LoginToken 对象
            LoginToken loginTokenAnnotation = handlerMethod.getMethodAnnotation(LoginToken.class);
            // 获取方法上面的 @ApiInterceptor 对象
            ApiInterceptor apiInterceptor = handlerMethod.getMethodAnnotation(ApiInterceptor.class);

            // 如果该方法上面有 @LoginToken 注解
            if (loginTokenAnnotation != null) {
                // 获取权限键
                String permissionKey = loginTokenAnnotation.permissionKey();

                // 用户登录
                if (StringUtils.isBlank(currentUser.getId())) {
                    HttpUtil.write(403, ApiResponse.error(ResponseMessage.NOT_LOGIN).code("401").toString());
                    return false;
                }

                // 接口权限验证
                if (StringUtils.isNotBlank(permissionKey)) {
                    if(!authService.hasPermission(permissionKey)) {
                        HttpUtil.write(403, ApiResponse.error(ResponseMessage.NOT_PERMISSION).toString());
                        return false;
                    }
                }
            }

            // ApiInterceptor 注解
            // 接口自定义前置拦截器
            if(apiInterceptor != null) {
                String[] methods = apiInterceptor.value();

                if(methods != null) {
                    for(String method : methods) {
                        if(!(boolean) Clazz.invokeStaticByMethodPath(method)) {
                            return false;
                        }
                    }
                }
            }
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        SysUserManager.removeCurrentUser();
    }
}
