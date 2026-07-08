package com.sky.config;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.pool2.impl.GenericObjectPoolConfig;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.redis.RedisVectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.Cache;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.util.StringUtils;
import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.redisson.config.SingleServerConfig;
import redis.clients.jedis.DefaultJedisClientConfig;
import redis.clients.jedis.HostAndPort;
import redis.clients.jedis.JedisPooled;
import redis.clients.jedis.RedisProtocol;

@Slf4j
@Configuration
public class RedisConfiguration implements CachingConfigurer {

    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory redisConnectionFactory) {
        // RedisTemplate 是项目里操作 Redis 的通用对象，适合存 Java 对象。
        // key 用字符串序列化，方便在 redis-cli 里直接看到正常 key；
        // value 用 JSON 序列化，避免 JDK 序列化产生不可读的二进制内容。
        RedisTemplate<String, Object> redisTemplate = new RedisTemplate<>();
        redisTemplate.setKeySerializer(new StringRedisSerializer());
        redisTemplate.setValueSerializer(new GenericJackson2JsonRedisSerializer());
        redisTemplate.setConnectionFactory(redisConnectionFactory);
        log.info("RedisTemplate 配置完成");
        return redisTemplate;
    }

    @Bean
    public StringRedisTemplate stringRedisTemplate(RedisConnectionFactory redisConnectionFactory) {
        // StringRedisTemplate 专门处理 String 类型 key/value。
        // 如果只是存简单字符串、计数、状态值，优先用它，比 RedisTemplate 更直接。
        StringRedisTemplate redisTemplate = new StringRedisTemplate();
        redisTemplate.setConnectionFactory(redisConnectionFactory);
        return redisTemplate;
    }

    @Bean
    public JedisPooled jedisPooled(
            @Value("${spring.data.redis.host}") String host,
            @Value("${spring.data.redis.port}") int port,
            @Value("${spring.data.redis.password}") String password,
            @Value("${spring.data.redis.database}") int database) {
        // Spring Data Redis 默认使用 Lettuce；Spring AI 的 RedisVectorStore 这里使用 JedisPooled。
        // 所以项目里会同时存在 RedisTemplate/Lettuce 和 JedisPooled：
        // - RedisTemplate：普通业务缓存
        // - JedisPooled：Redis Stack 向量检索
        return new JedisPooled(new GenericObjectPoolConfig<>(),
                new HostAndPort(host, port),
                buildJedisClientConfig(password, database));
    }

    @Bean(destroyMethod = "shutdown")
    public RedissonClient redissonClient(
            @Value("${spring.data.redis.host}") String host,
            @Value("${spring.data.redis.port}") int port,
            @Value("${spring.data.redis.password:}") String password,
            @Value("${spring.data.redis.database}") int database) {
        // RedissonClient 提供分布式锁能力（RLock、RAtomicLong 等），与现有 Lettuce/Jedis 共存。
        // 这里手动配置独立的 RedissonClient，不引入 redisson-spring-boot-starter，
        // 避免它的自动配置替换现有 RedisConnectionFactory，影响 RedisTemplate 和 RedisVectorStore。
        Config config = new Config();
        SingleServerConfig single = config.useSingleServer()
                .setAddress("redis://" + host + ":" + port)
                .setDatabase(database);
        if (StringUtils.hasText(password)) {
            single.setPassword(password);
        }
        log.info("RedissonClient 配置完成");
        return Redisson.create(config);
    }

    static DefaultJedisClientConfig buildJedisClientConfig(String password, int database) {
        // Redis Stack 镜像默认用户是 default。
        // RESP2 是更保守的协议选择，和当前 Jedis / Redis Stack 组合兼容性更稳。
        return DefaultJedisClientConfig.builder()
                .user("default")
                .password(StringUtils.hasText(password) ? password : null)
                .database(database)
                .protocol(RedisProtocol.RESP2)
                .build();
    }

    @Bean
    public CacheErrorHandler cacheErrorHandler() {
        // @Cacheable / @CacheEvict 默认在 Redis 异常时会把异常抛给业务接口。
        // 本项目的 Redis 主要是缓存和 AI 增强，不应该因为 Redis 临时不可用导致点餐主流程失败。
        // 所以这里自定义 CacheErrorHandler：只有 Redis 连接类异常会降级，其它编程错误继续抛出。
        return new CacheErrorHandler() {
            @Override
            public void handleCacheGetError(RuntimeException exception, Cache cache, Object key) {
                handleRedisCacheError("get", exception, cache, key);
            }

            @Override
            public void handleCachePutError(RuntimeException exception, Cache cache, Object key, Object value) {
                handleRedisCacheError("put", exception, cache, key);
            }

            @Override
            public void handleCacheEvictError(RuntimeException exception, Cache cache, Object key) {
                handleRedisCacheError("evict", exception, cache, key);
            }

            @Override
            public void handleCacheClearError(RuntimeException exception, Cache cache) {
                handleRedisCacheError("clear", exception, cache, null);
            }
        };
    }

    @Override
    public CacheErrorHandler errorHandler() {
        return cacheErrorHandler();
    }

    private static void handleRedisCacheError(String operation, RuntimeException exception, Cache cache, Object key) {
        if (!isRedisConnectionFailure(exception)) {
            throw exception;
        }
        log.warn("Redis缓存不可用, 操作={}. cache={}, key={}, error={}: {}",
                operation,
                cache == null ? "" : cache.getName(),
                key,
                exception.getClass().getSimpleName(),
                exception.getMessage());
    }

    private static boolean isRedisConnectionFailure(Throwable exception) {
        Throwable current = exception;
        while (current != null) {
            if (current instanceof RedisConnectionFailureException) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }

    @Bean
    @Lazy
    @ConditionalOnProperty(name = "sky.ai.vector-store.enabled", havingValue = "true")
    public RedisVectorStore redisVectorStore(JedisPooled jedisPooled, EmbeddingModel embeddingModel) {
        // RedisVectorStore 是 Spring AI 封装的向量库客户端。
        // 现在只用于“客服话术知识库 RAG”，不再存菜品/套餐动态菜单。
        // @Lazy 表示懒加载：只有 AI 话术检索真的用到向量库时才初始化，避免启动阶段被 Redis Stack 配置拖垮。
        // initializeSchema(true) 会尝试创建 RediSearch 向量索引。
        log.info("Initializing RedisVectorStore...");
        return RedisVectorStore.builder(jedisPooled, embeddingModel)
                .initializeSchema(true)
                .indexName("vector-index")
                .prefix("doc:")
                .build();
    }
}
