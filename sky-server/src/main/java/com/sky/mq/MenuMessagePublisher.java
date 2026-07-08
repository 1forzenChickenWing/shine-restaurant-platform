package com.sky.mq;

import com.sky.mq.message.MenuRefreshMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class MenuMessagePublisher {

    private final RabbitTemplate rabbitTemplate;

    public void sendMenuRefresh(String source, String action, Long businessId) {
        MenuRefreshMessage message = new MenuRefreshMessage(source, action, businessId, LocalDateTime.now());
        try {
            rabbitTemplate.convertAndSend(
                    RabbitMqConstants.EXCHANGE_NAME,
                    RabbitMqConstants.MENU_REFRESH_ROUTING_KEY,
                    message
            );
        } catch (AmqpException e) {
            log.warn("RabbitMQ 异常， source={}, action={}, businessId={}, error={}: {}",
                    source, action, businessId, e.getClass().getSimpleName(), e.getMessage());
        }
    }
}
