package com.you.config;

import com.you.utils.SSHConnectionUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.annotation.Resource;
import javax.sql.DataSource;

/**
 * 数据源配置类
 * @author yyf
 * @version 1.0
 * @date 2023/2/8
 */
@Configuration
public class DtaSourceConfig {

    @Resource
    private SSHConnectionUtils sshConnectionUtils;

    /**
     * 创建数据源 Bean
     * @return
     * @throws Exception
     */
    @Bean
    public DataSource dataSource() throws Exception {
        // 建立 SSH 连接（隧道）
        sshConnectionUtils.SSHConnection();

        // 创建 Druid 数据源
        return new DruidDataSourceWrapper();
    }
}
