package com.sky.mq;

import com.sky.mq.message.MenuRefreshMessage;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class MenuMessagePublisherTest {

    @Test
    void sendMenuRefreshPublishesToMenuRefreshRoute() {
        RabbitTemplate rabbitTemplate = mock(RabbitTemplate.class);
        MenuMessagePublisher publisher = new MenuMessagePublisher(rabbitTemplate);

        publisher.sendMenuRefresh("dish", "update", 6L);

        ArgumentCaptor<MenuRefreshMessage> messageCaptor = ArgumentCaptor.forClass(MenuRefreshMessage.class);
        verify(rabbitTemplate).convertAndSend(
                eq(RabbitMqConstants.EXCHANGE_NAME),
                eq(RabbitMqConstants.MENU_REFRESH_ROUTING_KEY),
                messageCaptor.capture()
        );
        assertEquals("dish", messageCaptor.getValue().getSource());
        assertEquals("update", messageCaptor.getValue().getAction());
        assertEquals(6L, messageCaptor.getValue().getBusinessId());
    }
}
