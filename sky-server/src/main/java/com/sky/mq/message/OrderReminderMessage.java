package com.sky.mq.message;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderReminderMessage implements Serializable {

    private Long orderId;
    private String orderNumber;
    private LocalDateTime remindedAt;
}
