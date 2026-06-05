package com.neko.blog.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.filter.CharacterEncodingFilter;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Value("${file.storage.type:local}")
    private String storageType;

    @Value("${file.storage.local.path:uploads}")
    private String localStoragePath;

    /**
     * 强制 UTF-8 编码，解决中文乱码问题
     */
    @Bean
    public FilterRegistrationBean<CharacterEncodingFilter> characterEncodingFilter() {
        CharacterEncodingFilter filter = new CharacterEncodingFilter();
        filter.setEncoding("UTF-8");
        filter.setForceEncoding(true);
        FilterRegistrationBean<CharacterEncodingFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(filter);
        registration.addUrlPatterns("/*");
        registration.setOrder(1);
        return registration;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 如果使用本地存储，配置静态资源访问
        if ("local".equals(storageType)) {
            Path uploadPath = Paths.get(localStoragePath).toAbsolutePath().normalize();
            String resourceLocation = uploadPath.toUri().toString();
            registry.addResourceHandler("/uploads/**")
                    .addResourceLocations(resourceLocation);
        }
    }
}

