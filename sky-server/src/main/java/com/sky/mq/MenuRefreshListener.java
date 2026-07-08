package com.sky.mq;

import com.sky.mq.message.MenuRefreshMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class MenuRefreshListener {

    private final CacheManager cacheManager;

    @RabbitListener(queues = RabbitMqConstants.MENU_REFRESH_QUEUE)
    public void onMenuRefresh(MenuRefreshMessage message) {
        log.info("收到菜单刷新消息: {}", message);

        // 菜品/套餐是强动态业务数据，用户端菜单缓存可以清理，
        // 但不再把菜单写进 RAG 向量库。AI 推荐菜单时通过 Tool Calling 实时查 MySQL，
        // 这样能避免“数据库已经变了，但向量库还是旧菜单”的一致性问题。
        clearCache("dish");
        clearCache("setmeal");
    }

    private void clearCache(String cacheName) {
        if (cacheManager.getCache(cacheName) != null) {
            cacheManager.getCache(cacheName).clear();
        }
    }
}
