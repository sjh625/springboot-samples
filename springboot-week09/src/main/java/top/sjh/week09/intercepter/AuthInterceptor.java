package top.sjh.week09.intercepter;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@Slf4j
public class AuthInterceptor implements HandlerInterceptor {
    public static final String HEADER_TOKEN_EXAMPLE = "admin";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String token = request.getHeader("Authorization");
        log.info("[认证拦截器] 进入认证检查 token={}", token); // 加一行日志！

        if (HEADER_TOKEN_EXAMPLE.equals(token)) {
            log.info("[认证拦截器] 认证通过");
            return true;
        }

        log.warn("[认证拦截器] 非法或未携带令牌 uri={}", request.getRequestURI());
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("text/plain;charset=UTF-8");
        response.getWriter().write("Unauthorized");
        return false;
    }
}
