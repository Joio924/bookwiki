package com.gec.bookwiki.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 静态资源映射配置
 * 将 /image/** 请求映射到项目 upload 目录，实现上传图片的访问
 * 例如：上传文件保存为 upload/xxx.jpg，浏览器访问 /image/xxx.jpg 即可查看
 */
@Configuration
public class FileUploadConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/image/**")
                .addResourceLocations("file:upload/");
    }
}
