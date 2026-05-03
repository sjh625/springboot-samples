package top.sjh.week09.config;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import top.sjh.week09.filter.AuthFilter;
import top.sjh.week09.filter.CORSFilter;
import top.sjh.week09.filter.CustomFilter;
import top.sjh.week09.filter.LogFilter;

@Configuration
public class FilterConfig {

//    @Bean
//    public FilterRegistrationBean<CORSFilter> corsFilter() {
//        FilterRegistrationBean<CORSFilter> registrationBean = new FilterRegistrationBean<>();
//        registrationBean.setFilter(new CORSFilter());
//        registrationBean.addUrlPatterns("/api/hello");
//        //数值越小越先执行:必须早于所有的过滤器,否则未认证/预检请求在中间被拦截时根本不会走到本过滤器
//        registrationBean.setOrder(Ordered.HIGHEST_PRECEDENCE);
////        registrationBean.setOrder(4);
//
//        return registrationBean;
//    }

    // 1. 注册 CustomFilter → 顺序 1
//    @Bean
//    public FilterRegistrationBean<CustomFilter> customFilterRegistration() {
//        FilterRegistrationBean<CustomFilter> registrationBean = new FilterRegistrationBean<>();
//        registrationBean.setFilter(new CustomFilter());
//        registrationBean.addUrlPatterns("/api/*"); // 拦截 /api 下所有
//        registrationBean.setOrder(1);
//        return registrationBean;
//    }

    // 2. 注册 AuthFilter → 顺序 2
//    @Bean
//    public FilterRegistrationBean<AuthFilter> authFilterRegistration() {
//        FilterRegistrationBean<AuthFilter> registrationBean = new FilterRegistrationBean<>();
//        registrationBean.setFilter(new AuthFilter());
//        registrationBean.addUrlPatterns("/api/*");
//        registrationBean.setOrder(2);
//        return registrationBean;
//    }

    // 3. 注册 LogFilter → 顺序 3
//    @Bean
//    public FilterRegistrationBean<LogFilter> logFilterRegistration() {
//        FilterRegistrationBean<LogFilter> registrationBean = new FilterRegistrationBean<>();
//        registrationBean.setFilter(new LogFilter());
//        registrationBean.addUrlPatterns("/api/*");
//        registrationBean.setOrder(3);
//        return registrationBean;
//    }
}