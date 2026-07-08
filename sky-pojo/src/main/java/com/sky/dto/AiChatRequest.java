package com.sky.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class AiChatRequest implements Serializable {

    private String message;
    private String conversationId;

    public boolean hasMessage() {
        return message != null && !message.trim().isEmpty();
    }

    public String normalizedMessage() {
        return message == null ? "" : message.trim();
    }
}
