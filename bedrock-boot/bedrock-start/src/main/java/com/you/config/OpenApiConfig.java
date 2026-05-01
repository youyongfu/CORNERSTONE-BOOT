package com.you.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import lombok.Data;
import org.springdoc.core.GroupedOpenApi;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger 配置类
 * @author yyf
 * @version 1.0
 * @date 2023/3/1
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "swagger")
public class OpenApiConfig {

    // API 文档标题
    private String title;

    // 姓名
    private String name;

    // URL
    private String url;

    // 邮箱
    private String email;

    // API 版本号
    private String version;

    // API 文档描述
    private String description;

    /**
     * 配置 API 文档的基础信息
     * @return
     */
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                // 设置 API 基本信息
                .info(new Info()
                        .title(title)
                        .version(version)
                        .description(description)
                        .contact(new Contact()
                                .name(name)
                                .url(url)
                                .email(email)));
    }

    /**
     * 将 API 按功能分组，便于管理和查看
     * @return
     */
    @Bean
    public GroupedOpenApi userApi() {
        return GroupedOpenApi.builder()
                // // 分组名称
                .group("default")
                // 扫描指定包下的 Controller
                .packagesToScan("com.you.controller")
                // 匹配指定路径的接口
                .pathsToMatch("/**")
                .build();
    }
}
