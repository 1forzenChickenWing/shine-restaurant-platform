package com.sky.service.impl;

import com.sky.ai.AiConversationContext;
import com.sky.ai.CustomerServiceKnowledgeService;
import com.sky.context.BaseContext;
import com.sky.dto.AiChatRequest;
import com.sky.service.AiChatService;
import com.sky.vo.AiChatMetaVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.nio.charset.StandardCharsets;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiChatServiceImpl implements AiChatService {

    private static final Long SSE_TIMEOUT = 120_000L;
    private static final MediaType TEXT_PLAIN_UTF8 = new MediaType("text", "plain", StandardCharsets.UTF_8);

    private final ChatClient chatClient;
    private final CustomerServiceKnowledgeService customerServiceKnowledgeService;

    @Override
    public SseEmitter chat(AiChatRequest request) {
        // SseEmitter 用来做服务端流式返回。
        // AI 回复不是一次性生成完再返回，而是模型生成一点，后端就推一点给小程序。
        SseEmitter emitter = new SseEmitter(SSE_TIMEOUT);

        // BaseContext 里保存的是登录拦截器解析出来的用户 ID。
        // conversationId 会带上 userId，方便把不同用户的多轮对话隔开。
        Long userId = BaseContext.getCurrentId();
        AiChatRequest safeRequest = request == null ? new AiChatRequest() : request;
        String conversationId = AiConversationContext.resolveConversationId(userId, safeRequest.getConversationId());

        if (!safeRequest.hasMessage()) {
            sendEvent(emitter, "meta", new AiChatMetaVO(conversationId));
            sendEvent(emitter, "error", "请输入想咨询的问题");
            emitter.complete();
            return emitter;
        }

        // meta 事件先把 conversationId 返回给前端。
        // 前端保存后，下一次提问带回来，后端才能接上同一段聊天记忆。
        sendEvent(emitter, "meta", new AiChatMetaVO(conversationId));

        String userMessage = safeRequest.normalizedMessage();

        // 这里是“知识库 RAG”的入口。
        // CustomerServiceKnowledgeService 会先用用户问题去 Redis Stack 检索相关知识文档，
        // 再把“参考知识 + 用户原问题”一起交给模型。
        // 菜品、套餐、订单这种实时数据不在这里查，仍然交给 Spring AI Tool Calling。
        String augmentedUserMessage = customerServiceKnowledgeService.buildAugmentedUserMessage(userMessage);

        chatClient.prompt()
                // 把 conversationId 传给 MessageChatMemoryAdvisor。
                // Advisor 会根据这个 ID 从 JDBC Chat Memory 里读写上下文。
                .advisors(advisor -> advisor.param(AiConversationContext.CHAT_MEMORY_CONVERSATION_ID, conversationId))
                .user(augmentedUserMessage)
                .stream()
                .content()
                .subscribe(
                        content -> sendEvent(emitter, "message", content),
                        error -> completeWithError(emitter, error),
                        () -> {
                            sendEvent(emitter, "done", "[DONE]");
                            emitter.complete();
                        }
                );

        return emitter;
    }

    private void completeWithError(SseEmitter emitter, Throwable error) {
        log.error("AI chat failed", error);
        sendEvent(emitter, "error", "AI 助手暂时不可用，请稍后再试");
        emitter.complete();
    }

    private void sendEvent(SseEmitter emitter, String name, Object data) {
        try {
            emitter.send(SseEmitter.event()
                    .name(name)
                    .data(data, eventMediaType(data)));
        } catch (Exception e) {
            log.warn("SSE event send failed. name={}", name, e);
            emitter.completeWithError(e);
        }
    }

    static MediaType eventMediaType(Object data) {
        // 字符串事件显式使用 UTF-8。
        // 之前小程序里出现过中文变成 ?????，就是因为 SSE 字符串编码没有固定下来。
        return data instanceof String ? TEXT_PLAIN_UTF8 : MediaType.APPLICATION_JSON;
    }
}
