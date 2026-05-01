package com.you.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * Redis 配置类
 * @author yyf
 * @version 1.0
 * @date 2023/2/3
 */
@Configuration
public class RedisConfig {

    /**
     * 配置 RedisTemplate
     * @param redisConnectionFactory
     * @return
     */
    @Bean
    RedisTemplate redisTemplate(RedisConnectionFactory redisConnectionFactory) {

        // 创建 RedisTemplate 实例
        RedisTemplate redisTemplate = new RedisTemplate();

        // 设置连接工厂（用于创建 Redis 连接）
        redisTemplate.setConnectionFactory(redisConnectionFactory);

        // 使用 Jackson2JsonRedisSerializer 实现 JSON 序列化
        Jackson2JsonRedisSerializer jackson2JsonRedisSerializer = new Jackson2JsonRedisSerializer(Object.class);
        jackson2JsonRedisSerializer.setObjectMapper(new ObjectMapper());

        // 配置序列化器
        redisTemplate.setKeySerializer(new StringRedisSerializer());
        // 配置 ObjectMapper 特性
        redisTemplate.setValueSerializer(jackson2JsonRedisSerializer);
        // Hash Key 序列化器
        redisTemplate.setHashKeySerializer(new StringRedisSerializer());
        // Hash Value 序列化器
        redisTemplate.setHashValueSerializer(jackson2JsonRedisSerializer);

        return redisTemplate;
    }

}
