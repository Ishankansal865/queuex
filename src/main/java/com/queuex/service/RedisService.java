package com.queuex.service;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class RedisService {

    private final RedisTemplate<String, String> redisTemplate;

    public RedisService(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    // Save data in Redis
    public void save(String key, String value) {

        redisTemplate.opsForValue().set(key, value);
    }

    // Get data from Redis
    public String get(String key) {

        return redisTemplate.opsForValue().get(key);
    }

    // Delete data from Redis
    public void delete(String key) {

        redisTemplate.delete(key);
    }

    // Save data with expiration time
    public void saveWithExpiry(String key, String value, long timeout) {

        redisTemplate.opsForValue()
                .set(key, value, timeout, TimeUnit.SECONDS);
    }

    public Boolean exists(String key) {
        return redisTemplate.hasKey(key);
    }

    public Long getTTL(String key) {
        return redisTemplate.getExpire(key, TimeUnit.SECONDS);
    }
}