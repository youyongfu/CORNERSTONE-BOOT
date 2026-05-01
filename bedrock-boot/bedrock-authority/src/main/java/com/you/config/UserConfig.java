package com.you.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "user")
public class UserConfig {

    // 默认密码（从配置文件读取）
    private String defaultPassword;

}
