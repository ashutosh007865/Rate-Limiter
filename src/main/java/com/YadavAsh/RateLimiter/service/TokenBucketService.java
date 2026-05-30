package com.YadavAsh.RateLimiter.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
@Service
public class TokenBucketService {
    @Autowired
    @Qualifier("doubleRedisTemplate")
    RedisTemplate<String, Double> doubleRedisTemplate;
    @Autowired
    @Qualifier("longRedisTemplate")
    RedisTemplate<String, Long> longRedisTemplate;

    public static final double MAX_TOKEN = 5;
    public static final double REFILL_RATE= 5.0/60000.0;


    public boolean isAllowed(String clientId){
        String tokenKey = "token_bucket:tokens:"+clientId;
        String timestampKey = "token_bucket:timestamp:"+clientId;

        Double currToken = doubleRedisTemplate.opsForValue().get(tokenKey);
        Long currTimestamp = longRedisTemplate.opsForValue().get(timestampKey);

        if(currToken == null && currTimestamp == null) {
            doubleRedisTemplate.opsForValue().set(tokenKey, MAX_TOKEN - 1);
            longRedisTemplate.opsForValue().set(timestampKey, System.currentTimeMillis());
            return true;
        }
        long elapsed = System.currentTimeMillis() - currTimestamp;
        double tokenToAdd = elapsed * REFILL_RATE;
        double newTokens = Math.min(currToken + tokenToAdd, MAX_TOKEN);
        if(newTokens>=1) {
            doubleRedisTemplate.opsForValue().set(tokenKey, newTokens - 1);
            longRedisTemplate.opsForValue().set(timestampKey, System.currentTimeMillis());
            return true;
        }
        return false;
    }
}
