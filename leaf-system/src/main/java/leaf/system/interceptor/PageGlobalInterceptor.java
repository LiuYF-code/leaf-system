package leaf.system.interceptor;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import leaf.system.biz.auth.service.SysAuthService;
import leaf.system.biz.user.domain.vo.SysUserVO;
import leaf.system.model.LSCurrentUser;
import leaf.system.core.SysUserManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;

/**
 * 系统-页面全局拦截器
 */
@Component
public class PageGlobalInterceptor implements HandlerInterceptor {
    @Autowired
    private SysAuthService authService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws ServletException, IOException {
//        response.setCharacterEncoding("GBK");
        String uri = request.getRequestURI();
        SysUserVO backendUser = authService.getUserIdByToken();
        // 设置登录用户
        SysUserManager.setCurrent(new LSCurrentUser(backendUser));

        if (uri.startsWith("/backend")) {
            if(authService.getUserIdByToken() == null) {
                response.sendRedirect("/backend/login");
                return false;
            }
        } else if (uri.startsWith("/log")) {
            // 查看该用户的角色是有包含获取日志的权限
            if (!authService.hasPermission("lspk:ls:log:get")) {
                request.getRequestDispatcher("/error/403.html").forward(request,response);
                return false;
            }
        }
        return true;
    }
}
