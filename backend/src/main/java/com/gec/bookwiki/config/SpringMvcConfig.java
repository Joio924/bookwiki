package com.gec.bookwiki.config;

import com.gec.bookwiki.interceptor.AdminInterceptor;
import com.gec.bookwiki.interceptor.LoginInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * SpringMvc配置：登录拦截器（校验 token）+ 管理员拦截器（校验角色）
 */
@Configuration
public class SpringMvcConfig implements WebMvcConfigurer {

    @Autowired
    LoginInterceptor loginInterceptor;

    @Autowired
    AdminInterceptor adminInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(loginInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/test/**",
                        "/redis/**",
                        "/user/login",
                        "/category/all",
                        "/ebook/list",
                        "/doc/all/**",
                        "/doc/vote/**",
                        "/content/findContent/**",
                        "/ebookSnapshot/**",
                        "/image/**",
                        "/upload"
                );

        // 管理端写操作 + 用户管理，只有 role=admin 才能调用
        registry.addInterceptor(adminInterceptor)
                .addPathPatterns(
                        "/ebook/save",
                        "/ebook/delete/**",
                        "/category/save",
                        "/category/delete/**",
                        "/doc/save",
                        "/doc/delete/**",
                        "/doc/remove",
                        "/user/list",
                        "/user/save",
                        "/user/delete/**",
                        "/user/resetPassword",
                        "/upload"
                );
    }
}
