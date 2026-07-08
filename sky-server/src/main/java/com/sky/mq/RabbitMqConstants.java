package com.sky.mq;

public final class RabbitMqConstants {

    private RabbitMqConstants() {
    }

    public static final String EXCHANGE_NAME = "sky.direct";

    public static final String ORDER_NOTIFY_QUEUE = "sky.order.notify.queue";
    public static final String ORDER_REMINDER_QUEUE = "sky.order.reminder.queue";
    public static final String MENU_REFRESH_QUEUE = "sky.menu.refresh.queue";

    public static final String ORDER_NOTIFY_ROUTING_KEY = "order.notify";
    public static final String ORDER_REMINDER_ROUTING_KEY = "order.reminder";
    public static final String MENU_REFRESH_ROUTING_KEY = "menu.refresh";
}
