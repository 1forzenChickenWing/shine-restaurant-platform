package com.sky.lock;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 基于 Redis + Lua 的固定窗口限流器。
 *
 * 为什么用 Lua：限流是"读取计数 -> 判断阈值 -> 写入计数 -> 设置过期"的组合操作，
 * 拆成多条独立 Redis 命令在并发下会有竞态——两个请求可能都读到"未超限"然后双双放行。
 * Lua 脚本在 Redis 单线程里原子执行，把这一组操作变成不可分割的整体，避免竞态。
 *
 * 降级：Redis 不可用时按项目一贯策略放行，不让限流器故障拖垮催单这类非核心功能。
 * 代价是 Redis 故障期间限流失效，但催单本身不涉及资金，可接受。
 */
@Slf4j
@Component
public class RateLimiter {

    private static final DefaultRedisScript<Long> RATE_LIMIT_SCRIPT;

    static {
        RATE_LIMIT_SCRIPT = new DefaultRedisScript<>();
        // KEYS[1] = 限流 key
        // ARGV[1] = 窗口内最大次数 limit
        // ARGV[2] = 窗口秒数 window
        // 返回 1 = 放行，0 = 已超限拒绝
        RATE_LIMIT_SCRIPT.setScriptText(
                "local current = redis.call('INCR', KEYS[1]) " +
                "if current == 1 then redis.call('EXPIRE', KEYS[1], tonumber(ARGV[2])) end " +
                "if current > tonumber(ARGV[1]) then return 0 else return 1 end"
        );
        RATE_LIMIT_SCRIPT.setResultType(Long.class);
    }

    private final StringRedisTemplate redisTemplate;

    public RateLimiter(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * 尝试在固定窗口内获取一次访问资格。
     *
     * @param key           限流 key，建议带业务维度，如 userId + orderId
     * @param limit         窗口内最大次数
     * @param windowSeconds 窗口秒数
     * @return true 放行，false 已超限
     */
    public boolean tryAcquire(String key, int limit, int windowSeconds) {
        try {
            Long result = redisTemplate.execute(
                    RATE_LIMIT_SCRIPT,
                    List.of(key),
                    String.valueOf(limit),
                    String.valueOf(windowSeconds));
            return result != null && result == 1L;
        } catch (RuntimeException ex) {
            // Redis 不可用时放行，不阻断主业务；限流是保护性措施，故障期间允许通过。
            log.warn("限流器 Redis 不可用，临时放行。key={}, error={}: {}",
                    key, ex.getClass().getSimpleName(), ex.getMessage());
            return true;
        }
    }
}
