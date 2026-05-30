package com.YadavAsh.RateLimiter.controller;

import com.YadavAsh.RateLimiter.service.RateLimiterService;
import com.YadavAsh.RateLimiter.service.TokenBucketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ApiController {
    @Autowired
    RateLimiterService rateLimiterService;
    @Autowired
    TokenBucketService tokenBucketService;
@GetMapping("/test")
    public ResponseEntity<String> handleRequest(@RequestHeader("X-Client-Id") String clientId){
        if(rateLimiterService.isAllowed(clientId)){
            return ResponseEntity.ok("succesfull");
        }
        else{
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body("Rate Limit Exceed");
        }
    }
    @GetMapping("/test_bucket")
    public ResponseEntity<String> handleRequestBucket(@RequestHeader("X-Client-Id") String clientId){
        if(tokenBucketService.isAllowed(clientId)){
            return ResponseEntity.ok("hurray!! succesfull");
        }
        else{
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body("Bucket full wait for some time");
        }
    }
}
