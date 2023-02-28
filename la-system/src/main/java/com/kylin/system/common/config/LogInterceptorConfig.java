package com.kylin.system.common.config;

/**
 * @author wuhao
 * @version 1.0 - 2022/6/28
 */

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.config.annotation.InterceptorRegistration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;


@Component
public class LogInterceptorConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        InterceptorRegistration addInterceptor = registry.addInterceptor(new AccessLogInterceptor());

        // 排除配置
        addInterceptor.excludePathPatterns("/error");
        addInterceptor.order(-99);

        // 拦截配置
        addInterceptor.addPathPatterns("/**");
    }
}
