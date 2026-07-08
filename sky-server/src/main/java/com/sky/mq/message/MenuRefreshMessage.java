package com.sky.mq.message;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MenuRefreshMessage implements Serializable {

    private String source;
    private String action;
    private Long businessId;
    private LocalDateTime occurredAt;
}
