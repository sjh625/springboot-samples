package top.sjh.week09.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import top.sjh.week09.intercepter.AuthInterceptor;
import top.sjh.week09.intercepter.LogInterceptor;

@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    private final LogInterceptor logInterceptor;
    private final AuthInterceptor authInterceptor;


    @Override
    public void addInterceptors(InterceptorRegistry registry) {
//多个拦截器的执行顺序,和代码写在哪里无关,取决于order 的值,值越小忧先级越高
        registry.addInterceptor(authInterceptor).addPathPatterns("/api/**").order(2);
        registry.addInterceptor(logInterceptor).addPathPatterns("/api/**").order(1);
    }

}