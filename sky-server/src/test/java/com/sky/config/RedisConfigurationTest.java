package com.sky.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.cache.Cache;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.data.redis.RedisConnectionFailureException;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;

class RedisConfigurationTest {

    @Test
    void buildJedisClientConfigDoesNotAuthenticateWhenPasswordIsBlank() {
        assertNull(RedisConfiguration.buildJedisClientConfig("", 0).getPassword());
    }

    @Test
    @DisplayName("Redis cache failures should not break business requests")
    void cacheErrorHandlerSwallowsRedisConnectionFailures() {
        CacheErrorHandler handler = new RedisConfiguration().cacheErrorHandler();
        Cache cache = mock(Cache.class);
        RedisConnectionFailureException exception = new RedisConnectionFailureException("redis down");

        assertDoesNotThrow(() -> handler.handleCacheGetError(exception, cache, "dish::1"));
        assertDoesNotThrow(() -> handler.handleCachePutError(exception, cache, "dish::1", "value"));
        assertDoesNotThrow(() -> handler.handleCacheEvictError(exception, cache, "dish::1"));
        assertDoesNotThrow(() -> handler.handleCacheClearError(exception, cache));
    }
}
