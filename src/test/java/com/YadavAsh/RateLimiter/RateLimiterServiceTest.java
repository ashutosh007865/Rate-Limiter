package com.YadavAsh.RateLimiter;

import com.YadavAsh.RateLimiter.service.RateLimiterService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import org.springframework.data.redis.core.script.RedisScript;
import java.util.List;

@ExtendWith(MockitoExtension.class)
public class RateLimiterServiceTest {

    @Mock
    RedisTemplate<String, Integer> redisTemplate; // match type in your service

    @InjectMocks
    RateLimiterService rateLimiterService;

    @Test
    void shouldAllowRequest() {
        when(redisTemplate.execute(
                any(RedisScript.class),
                anyList(),
                anyString(),
                anyString()))
                .thenReturn(1L);

        boolean result = rateLimiterService.isAllowed("user123");

        assertTrue(result);
    }

    @Test
    void shouldBlockRequest() {
        when(redisTemplate.execute(any(RedisScript.class), anyList(), anyString(), anyString()))
                .thenReturn(0L);
        boolean result = rateLimiterService.isAllowed("user123");
        assertFalse(result);
    }

    @Test
    void shouldFailClosedWhenRedisDown() {
        when(redisTemplate.execute(any(RedisScript.class), anyList(), anyString(), anyString()))
                .thenThrow(new RuntimeException("Redis down"));
        boolean result = rateLimiterService.isAllowed("user123");
        assertFalse(result);
    }
}