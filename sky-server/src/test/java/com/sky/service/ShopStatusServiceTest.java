package com.sky.service;

import com.sky.constant.StatusConstant;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ShopStatusServiceTest {

    @Test
    void queryStatusFallsBackToOpenWhenRedisUnavailable() {
        RedisTemplate<String, Object> redisTemplate = mock(RedisTemplate.class);
        ValueOperations<String, Object> valueOperations = mock(ValueOperations.class);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get(ShopStatusService.SHOP_STATUS_KEY))
                .thenThrow(new RedisConnectionFailureException("redis down"));

        ShopStatusService service = new ShopStatusService(redisTemplate);

        assertEquals(StatusConstant.ENABLE, service.queryStatus());
    }

    @Test
    void setStatusUpdatesLocalFallbackWhenRedisUnavailable() {
        RedisTemplate<String, Object> redisTemplate = mock(RedisTemplate.class);
        ValueOperations<String, Object> valueOperations = mock(ValueOperations.class);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        doThrow(new RedisConnectionFailureException("redis down"))
                .when(valueOperations)
                .set(ShopStatusService.SHOP_STATUS_KEY, StatusConstant.DISABLE);

        ShopStatusService service = new ShopStatusService(redisTemplate);

        assertDoesNotThrow(() -> service.setStatus(StatusConstant.DISABLE));
        assertEquals(StatusConstant.DISABLE, service.queryStatus());
    }
}
