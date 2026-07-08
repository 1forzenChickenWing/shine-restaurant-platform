package com.sky.service;

import com.sky.dto.AiChatRequest;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

public interface AiChatService {

    SseEmitter chat(AiChatRequest request);
}
