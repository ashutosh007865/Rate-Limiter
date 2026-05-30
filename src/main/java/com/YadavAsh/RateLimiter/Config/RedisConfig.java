package com.YadavAsh.RateLimiter.Config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericToStringSerializer;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
public class RedisConfig {
    @Bean
    public RedisTemplate<String, Integer> redisTemplate(RedisConnectionFactory connectionFactory){
        RedisTemplate<String, Integer> template = new RedisTemplate<>();
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new GenericToStringSerializer<>(Integer.class));
        template.setConnectionFactory(connectionFactory);
        return template;
    }
    @Bean
    public RedisTemplate<String, Double>doubleRedisTemplate(RedisConnectionFactory connectionFactory){
           RedisTemplate<String, Double> doubleTemplate = new RedisTemplate<>();
           doubleTemplate.setKeySerializer(new StringRedisSerializer());
           doubleTemplate.setValueSerializer(new GenericToStringSerializer<>(Double.class));
           doubleTemplate.setConnectionFactory(connectionFactory);
           return doubleTemplate;
    }
    @Bean
    public RedisTemplate<String, Long>longRedisTemplate(RedisConnectionFactory connectionFactory){
        RedisTemplate<String, Long> doubleTemplate = new RedisTemplate<>();
        doubleTemplate.setKeySerializer(new StringRedisSerializer());
        doubleTemplate.setValueSerializer(new GenericToStringSerializer<>(Long.class));
        doubleTemplate.setConnectionFactory(connectionFactory);
        return doubleTemplate;
    }
}
