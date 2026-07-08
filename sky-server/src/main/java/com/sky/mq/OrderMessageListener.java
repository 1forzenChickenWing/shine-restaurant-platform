package com.sky.mq;

import cn.hutool.json.JSONUtil;
import com.sky.mq.message.OrderNotifyMessage;
import com.sky.mq.message.OrderReminderMessage;
import com.sky.websocket.WebSocketServer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderMessageListener {

    private final WebSocketServer webSocketServer;

    @RabbitListener(queues = RabbitMqConstants.ORDER_NOTIFY_QUEUE)
    public void onOrderPaid(OrderNotifyMessage message) {
        log.info("收到订单支付成功消息: {}", message);
        sendToMerchant(1, message.getOrderId(), "订单号：" + message.getOrderNumber());
    }

    @RabbitListener(queues = RabbitMqConstants.ORDER_REMINDER_QUEUE)
    public void onOrderReminder(OrderReminderMessage message) {
        log.info("收到用户催单消息: {}", message);
        sendToMerchant(2, message.getOrderId(), message.getOrderNumber());
    }

    private void sendToMerchant(Integer type, Long orderId, String content) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("type", type);
        payload.put("orderId", orderId);
        payload.put("content", content);
        try {
            webSocketServer.sentTOAllClient(JSONUtil.toJsonStr(payload));
        } catch (Exception e) {
            log.error("商家端 WebSocket 通知发送失败，orderId={}", orderId, e);
        }
    }
}
