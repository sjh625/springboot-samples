package top.sjh.week09.filter;

import jakarta.servlet.*;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;


/**
 * @author S恏X
 */
@Slf4j
public class CustomFilter implements Filter {
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        log.info("CustomFilter 创建过滤器");
    }

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        log.info("CustomFilter 拦截请求,做日志的记录,安全或权限的认证");
        log.info("CustomFilter 放行，访问 /api/hello 接口");
        filterChain.doFilter(servletRequest, servletResponse);
        log.info("接口执行完毕,返回 CustomFilter 处理");
    }

    @Override
    public void destroy() {
        log.info("CustomFilter 过滤器销毁");
    }
}
