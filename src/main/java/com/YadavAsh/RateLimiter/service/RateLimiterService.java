package com.YadavAsh.RateLimiter.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class RateLimiterService {
    @Autowired
    public RedisTemplate<String,Integer> redisTemplate;
    public static final int MAX_REQUESTS = 5;
    public static final long WINDOW_SECONDS = 60;

    public boolean isAllowed(String clientId){
        String key = "rate_limit:" + clientId;
        var count = redisTemplate.opsForValue().get(key);
        if(count==null) {
            redisTemplate.opsForValue().set(key, 1,WINDOW_SECONDS, TimeUnit.SECONDS);
            return true;
        }
        if(count<MAX_REQUESTS){
            redisTemplate.opsForValue().increment(key);
            return true;
        }
        return false;

    }
 }
