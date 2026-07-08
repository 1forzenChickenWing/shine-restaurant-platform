package com.sky.config;

import com.sky.mq.RabbitMqConstants;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfiguration {

    @Bean
    public DirectExchange skyDirectExchange() {
        return new DirectExchange(RabbitMqConstants.EXCHANGE_NAME, true, false);
    }

    @Bean
    public Queue orderNotifyQueue() {
        return new Queue(RabbitMqConstants.ORDER_NOTIFY_QUEUE, true);
    }

    @Bean
    public Queue orderReminderQueue() {
        return new Queue(RabbitMqConstants.ORDER_REMINDER_QUEUE, true);
    }

    @Bean
    public Queue menuRefreshQueue() {
        return new Queue(RabbitMqConstants.MENU_REFRESH_QUEUE, true);
    }

    @Bean
    public Binding orderNotifyBinding(@Qualifier("orderNotifyQueue") Queue orderNotifyQueue,
                                      DirectExchange skyDirectExchange) {
        return BindingBuilder.bind(orderNotifyQueue)
                .to(skyDirectExchange)
                .with(RabbitMqConstants.ORDER_NOTIFY_ROUTING_KEY);
    }

    @Bean
    public Binding orderReminderBinding(@Qualifier("orderReminderQueue") Queue orderReminderQueue,
                                        DirectExchange skyDirectExchange) {
        return BindingBuilder.bind(orderReminderQueue)
                .to(skyDirectExchange)
                .with(RabbitMqConstants.ORDER_REMINDER_ROUTING_KEY);
    }

    @Bean
    public Binding menuRefreshBinding(@Qualifier("menuRefreshQueue") Queue menuRefreshQueue,
                                      DirectExchange skyDirectExchange) {
        return BindingBuilder.bind(menuRefreshQueue)
                .to(skyDirectExchange)
                .with(RabbitMqConstants.MENU_REFRESH_ROUTING_KEY);
    }

    @Bean
    public MessageConverter rabbitMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, MessageConverter rabbitMessageConverter) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(rabbitMessageConverter);
        return rabbitTemplate;
    }
}
