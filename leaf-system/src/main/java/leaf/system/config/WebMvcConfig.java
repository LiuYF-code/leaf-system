package leaf.system.config;

import leaf.system.core.SysLog;
import leaf.system.interceptor.PageGlobalInterceptor;
import leaf.system.interceptor.ApiGlobalInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 系统-web配置
 *
 * @author LiuYF
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    /**
     * Vue History 路由回退
     * 前端构建产物中的页面路由由 Vue Router 处理，直接访问或刷新
     * /backend/** 时统一返回入口页，避免后端因找不到静态资源而返回空响应。
     */
    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addViewController("/backend")
                .setViewName("forward:/index.html");
        registry.addViewController("/backend/**")
                .setViewName("forward:/index.html");
        registry.addViewController("/index")
                .setViewName("forward:/index.html");
    }

    /**
     * application配置文件参数
     */
    @Autowired
    private Environment environment;

    @Autowired
    private ApiGlobalInterceptor apiGlobalInterceptor;
    @Autowired
    private PageGlobalInterceptor pageGlobalInterceptor;

    /**
     * 拦截器配置
     *
     * @param registry InterceptorRegistry
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 接口全局拦截器
        registry.addInterceptor(apiGlobalInterceptor)
                // 接口
                .addPathPatterns("/api/**")
                // 系统接口
                .addPathPatterns("/system/api/**");
        // 页面全局拦截器
        registry.addInterceptor(pageGlobalInterceptor)
                .addPathPatterns("/backend/index**")
                // 拦截后台页面
                .addPathPatterns("/backend/pages/**")
                // 拦截日志页面检查登录
                .addPathPatterns("/log/**");
    }

    /**
     * Cross-Origin Resource Sharing跨源资源共享配置
     *
     * @param registry registry
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        if ("true".equals(environment.getProperty("leaf.global.cors"))) {
            registry.addMapping("/**")
                    // 是否发送Cookie
                    .allowCredentials(true)
                    // 使用模式匹配
                    .allowedOriginPatterns("*")
                    .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                    .allowedHeaders("*");
            SysLog.app("【web配置-跨源资源共享配置】系统开启全局跨域");
        } else {
            SysLog.app("【web配置-跨源资源共享配置】系统未开启全局跨域");
        }
    }
}
