package com.sky.service;

import com.sky.constant.StatusConstant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Service
@RequiredArgsConstructor
public class ShopStatusService {

    public static final String SHOP_STATUS_KEY = "SHOP_STATUS";

    private final RedisTemplate<String, Object> redisTemplate;
    private final AtomicInteger localStatus = new AtomicInteger(StatusConstant.ENABLE);

    public void setStatus(Integer status) {
        localStatus.set(status);
        try {
            redisTemplate.opsForValue().set(SHOP_STATUS_KEY, status);
        } catch (RedisConnectionFailureException e) {
            log.warn("Redis unavailable, shop status saved in local memory only. status={}, error={}: {}",
                    status, e.getClass().getSimpleName(), e.getMessage());
        }
    }

    public Integer queryStatus() {
        try {
            Object value = redisTemplate.opsForValue().get(SHOP_STATUS_KEY);
            Integer status = parseStatus(value);
            if (status != null) {
                localStatus.set(status);
                return status;
            }
        } catch (RedisConnectionFailureException e) {
            log.warn("Redis unavailable, use local shop status. status={}, error={}: {}",
                    localStatus.get(), e.getClass().getSimpleName(), e.getMessage());
        }
        return localStatus.get();
    }

    private Integer parseStatus(Object value) {
        if (value instanceof Integer status) {
            return status;
        }
        if (value instanceof Number number) {
            return number.intValue();
        }
        if (value instanceof String text) {
            try {
                return Integer.valueOf(text);
            } catch (NumberFormatException e) {
                log.warn("Invalid shop status in Redis: {}", text);
            }
        }
        return null;
    }
}
