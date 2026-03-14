package com.example.jizhangadmin.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

import java.io.IOException;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns(
                        "http://localhost:5173",
                        "http://localhost:8080",
                        "https://*.cpolar.top",
                        "http://*.cpolar.top"
                )
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }

    /**
     * 静态资源与 SPA 回退：static 目录下为前端打包产物；访问 / 或前端路由时返回 index.html。
     * 先单独映射 /assets/**，避免自定义 resolver 导致 403；再处理 /** 与 SPA 回退。
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 优先：直接提供 assets，不经过自定义 resolver（避免 403）
        registry.addResourceHandler("/assets/**")
                .addResourceLocations("classpath:/static/assets/");
        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/")
                .resourceChain(true)
                .addResolver(new PathResourceResolver() {
                    @Override
                    protected Resource getResource(String resourcePath, Resource location) throws IOException {
                        if (resourcePath == null) return null;
                        String path = resourcePath.startsWith("/") ? resourcePath.substring(1) : resourcePath;
                        if (path.startsWith("api") || path.startsWith("admin")) return null;
                        if (path.equals("") || path.equals("index.html"))
                            return location.createRelative("index.html");
                        Resource resource = location.createRelative(path);
                        if (resource.exists() && resource.isReadable()) return resource;
                        return location.createRelative("index.html");
                    }
                });
    }
}
