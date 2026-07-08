package com.sky.mq;

import com.sky.mq.message.OrderNotifyMessage;
import com.sky.mq.message.OrderReminderMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderMessagePublisher {

    private final RabbitTemplate rabbitTemplate;

    public void sendOrderPaid(Long orderId, String orderNumber) {
        OrderNotifyMessage message = new OrderNotifyMessage(orderId, orderNumber, LocalDateTime.now());
        send(RabbitMqConstants.ORDER_NOTIFY_ROUTING_KEY, message, orderId);
    }

    public void sendOrderReminder(Long orderId, String orderNumber) {
        OrderReminderMessage message = new OrderReminderMessage(orderId, orderNumber, LocalDateTime.now());
        send(RabbitMqConstants.ORDER_REMINDER_ROUTING_KEY, message, orderId);
    }

    private void send(String routingKey, Object message, Long orderId) {
        try {
            rabbitTemplate.convertAndSend(RabbitMqConstants.EXCHANGE_NAME, routingKey, message);
        } catch (AmqpException e) {
            log.warn("RabbitMQ 发送异常 routingKey={}, orderId={}, error={}: {}",
                    routingKey, orderId, e.getClass().getSimpleName(), e.getMessage());
        }
    }
}
