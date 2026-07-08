package com.sky.mq;

import com.sky.mq.message.OrderNotifyMessage;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class OrderMessagePublisherTest {

    @Test
    void sendOrderPaidPublishesToOrderNotifyRoute() {
        RabbitTemplate rabbitTemplate = mock(RabbitTemplate.class);
        OrderMessagePublisher publisher = new OrderMessagePublisher(rabbitTemplate);

        publisher.sendOrderPaid(10L, "202606301001");

        ArgumentCaptor<OrderNotifyMessage> messageCaptor = ArgumentCaptor.forClass(OrderNotifyMessage.class);
        verify(rabbitTemplate).convertAndSend(
                eq(RabbitMqConstants.EXCHANGE_NAME),
                eq(RabbitMqConstants.ORDER_NOTIFY_ROUTING_KEY),
                messageCaptor.capture()
        );
        assertEquals(10L, messageCaptor.getValue().getOrderId());
        assertEquals("202606301001", messageCaptor.getValue().getOrderNumber());
    }
}
