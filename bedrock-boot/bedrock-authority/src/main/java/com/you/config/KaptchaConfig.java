package com.you.config;

import com.google.code.kaptcha.impl.DefaultKaptcha;
import com.google.code.kaptcha.util.Config;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Properties;

/**
 * 生成图形验证码 配置类
 * @author yyf
 * @version 1.0
 * @date 2023/2/3
 */
@Configuration
public class KaptchaConfig {

    @Bean
    public DefaultKaptcha producer() {

        Properties properties = new Properties();
        // 设置验证码图片是否显示边框
        properties.put("kaptcha.border", "no");
        // 设置验证码文本的字体颜色
        properties.put("kaptcha.textproducer.font.color", "black");
        // 设置验证码中每个字符之间的间隔
        properties.put("kaptcha.textproducer.char.space", "4");
        // 设置验证码图片的高度
        properties.put("kaptcha.image.height", "40");
        // 设置验证码图片的宽度
        properties.put("kaptcha.image.width", "120");
        // 设置验证码文本的字体大小
        properties.put("kaptcha.textproducer.font.size", "30");   //字体大小

        // 用配置好的 Properties 对象创建 Config 实例
        Config config = new Config(properties);

        DefaultKaptcha defaultKaptcha = new DefaultKaptcha();
        defaultKaptcha.setConfig(config);

        return defaultKaptcha;
    }
}
