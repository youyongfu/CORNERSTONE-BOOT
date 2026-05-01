package com.you.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 跨域 配置类
 * @author yyf
 * @version 1.0
 * @date 2023/2/3
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    /**
     * 构建 CORS 配置对象
     * 定义允许跨域访问的规则
     * @return
     */
    private CorsConfiguration buildConfig() {
        CorsConfiguration corsConfiguration = new CorsConfiguration();
        // 允许任何域名访问
        corsConfiguration.addAllowedOrigin("*");
        // 允许任何请求头
        corsConfiguration.addAllowedHeader("*");
        // 允许任何类型请求
        corsConfiguration.addAllowedMethod("*");
        // 暴露自定义响应头给前端
        corsConfiguration.addExposedHeader("Authorization");
        return corsConfiguration;
    }

    /**
     * 注册 CORS 过滤器
     * @return
     */
    @Bean
    public CorsFilter corsFilter() {
        // 创建基于 URL 的 CORS 配置源
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        // 为所有路径（/**）注册 CORS 配置
        source.registerCorsConfiguration("/**", buildConfig());
        // 创建 CORS 过滤器
        return new CorsFilter(source);
    }

    /**
     * 通过 Spring MVC 拦截器实现
     * @param registry
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry
                // 设置允许跨域的路径
                .addMapping("/**")
                // 设置允许跨域请求的域名
                .allowedOrigins("*")
                // 设置允许的方法
                .allowedMethods("GET", "POST", "DELETE", "PUT")
                // 预检请求的有效期
                .maxAge(3600);
    }

}
