package com.YadavAsh.RateLimiter.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;

@Service
@Slf4j
public class TokenBucketService {
    @Autowired
    public RedisTemplate<String,Integer> redisTemplate;

    public static final double MAX_TOKEN = 5;
    public static final double REFILL_RATE= 5.0/60000.0;


    public boolean isAllowed(String clientId) {
        try {
            String tokenKey = "token_bucket:tokens:" + clientId;
            String timestampKey = "token_bucket:timestamp:" + clientId;

            RedisScript<Long> script = RedisScript.of(RATE_LIMIT_SCRIPT, Long.class);

            Long result = redisTemplate.execute(
                    script,
                    Arrays.asList(tokenKey, timestampKey),
                    String.valueOf(MAX_TOKEN),
                    String.valueOf(REFILL_RATE)
            );

            return result != null && result == 1L;
        }
        catch (Exception e) {
            log.error("Redis unavailable — failing closed for clientId: {}", clientId, e);
            return false;
        }
    }

    private static final String RATE_LIMIT_SCRIPT = """
    local tokenKey = KEYS[1]
    local timestampKey = KEYS[2]
    local maxlimit = tonumber(ARGV[1])
    local refillRate = tonumber(ARGV[2])
    
    local currToken = redis.call('GET', tokenKey)
    local currTimeStamp = redis.call('GET', timestampKey)
    local now = tonumber(redis.call('TIME')[1]) * 1000
    
    if currToken == false and currTimeStamp == false then
        redis.call('SET', tokenKey, maxlimit - 1)
        redis.call('SET', timestampKey, now)
        return 1
    end
    
    local elapsed = now - tonumber(currTimeStamp)
    local tokensToAdd = elapsed * refillRate
    local newTokens = math.min(tokensToAdd + tonumber(currToken), maxlimit)
    
    if newTokens >= 1 then
        redis.call('SET', tokenKey, newTokens - 1)
        redis.call('SET', timestampKey, now)
        return 1
    else
        return 0
    end
    """;
}
