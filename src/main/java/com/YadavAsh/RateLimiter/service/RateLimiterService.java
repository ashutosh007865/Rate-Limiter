package com.YadavAsh.RateLimiter.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class RateLimiterService {
    @Autowired
    public RedisTemplate<String,Integer> redisTemplate;
    public static final int MAX_REQUESTS = 5;
    public static final long WINDOW_SECONDS = 60;

    public boolean isAllowed(String clientId) {
        try {
            String key = "rate_limit:" + clientId;

            RedisScript<Long> script = RedisScript.of(RATE_LIMIT_SCRIPT, Long.class);

            Long result = redisTemplate.execute(
                    script,
                    Collections.singletonList(key),
                    String.valueOf(MAX_REQUESTS),
                    String.valueOf(WINDOW_SECONDS)
            );

            return result != null && result == 1L;
        }
        catch (Exception e) {
            log.error("Redis unavailable — failing closed for clientId: {}", clientId, e);
            return false;
        }
    }
    private static final String RATE_LIMIT_SCRIPT = """
    local key = KEYS[1]
    local limit = tonumber(ARGV[1])
    local window = tonumber(ARGV[2])
    
    local current = redis.call('GET', key)
    
    if current == false then
        redis.call('SET', key, 1)
        redis.call('EXPIRE', key, window)
        return 1
    elseif tonumber(current) < limit then
        redis.call('INCR', key)
        return 1
    else
        return 0
    end
    """;
 }
