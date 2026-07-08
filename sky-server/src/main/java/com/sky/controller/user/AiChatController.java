package com.sky.controller.user;

import com.sky.dto.AiChatRequest;
import com.sky.service.AiChatService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Slf4j
@RestController
@RequestMapping("/user/ai")
@RequiredArgsConstructor
@Api(tags = "C端AI助手接口")
public class AiChatController {

    private final AiChatService aiChatService;

    @PostMapping(value = "/chat", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @ApiOperation("AI点餐助手SSE对话")
    public SseEmitter chat(@RequestBody AiChatRequest request) {
        log.info("用户发起AI对话: {}", request == null ? "" : request.normalizedMessage());
        return aiChatService.chat(request);
    }
}
