package com.you.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springdoc.core.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import lombok.Data;

/**
 * Swagger配置类
 * @author yyf
 * @version 1.0
 * @date 2023/3/1
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "swagger")
public class OpenApiConfig {

    private String title;
    private String name;
    private String url;
    private String email;
    private String version;
    private String description;

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title(title)
                        .version(version)
                        .description(description)
                        .contact(new Contact()
                                .name(name)
                                .url(url)
                                .email(email)));
    }

    @Bean
    public GroupedOpenApi userApi() {
        return GroupedOpenApi.builder()
                .group("default")
                .packagesToScan("com.you.controller")  // 替代原来的 basePackage
                .pathsToMatch("/**")                    // 替代原来的 PathSelectors.any()
                .build();
    }
}
