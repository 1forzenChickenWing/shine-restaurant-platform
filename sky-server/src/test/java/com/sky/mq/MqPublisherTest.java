package com.sky.mq;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpConnectException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;

class MqPublisherTest {

    @Test
    void orderPublisherDoesNotBreakBusinessWhenRabbitMqUnavailable() {
        RabbitTemplate rabbitTemplate = mock(RabbitTemplate.class);
        doThrow(new AmqpConnectException(new RuntimeException("rabbit down")))
                .when(rabbitTemplate)
                .convertAndSend(eq(RabbitMqConstants.EXCHANGE_NAME), any(String.class), any(Object.class));

        OrderMessagePublisher publisher = new OrderMessagePublisher(rabbitTemplate);

        assertDoesNotThrow(() -> publisher.sendOrderPaid(1L, "ORDER001"));
        assertDoesNotThrow(() -> publisher.sendOrderReminder(1L, "ORDER001"));
    }

    @Test
    void menuPublisherDoesNotBreakBusinessWhenRabbitMqUnavailable() {
        RabbitTemplate rabbitTemplate = mock(RabbitTemplate.class);
        doThrow(new AmqpConnectException(new RuntimeException("rabbit down")))
                .when(rabbitTemplate)
                .convertAndSend(eq(RabbitMqConstants.EXCHANGE_NAME), any(String.class), any(Object.class));

        MenuMessagePublisher publisher = new MenuMessagePublisher(rabbitTemplate);

        assertDoesNotThrow(() -> publisher.sendMenuRefresh("dish", "update", 1L));
    }
}
