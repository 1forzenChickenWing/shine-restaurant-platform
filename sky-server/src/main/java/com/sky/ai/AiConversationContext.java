package com.sky.ai;

import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class AiConversationContext {

    // Spring AI 的 MessageChatMemoryAdvisor 需要这个参数名来识别“当前是哪一个会话”。
    // AiChatServiceImpl 每次调用模型前都会把 conversationId 放进去，
    // 这样同一个用户的多轮对话才能读写到同一组聊天记忆。
    public static final String CHAT_MEMORY_CONVERSATION_ID = "chat_memory_conversation_id";

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private AiConversationContext() {
    }

    public static String resolveConversationId(Long userId, String conversationId) {
        // 前端已经传 conversationId：说明这是同一轮会话的后续问题，直接复用。
        if (StringUtils.hasText(conversationId)) {
            return conversationId.trim();
        }
        // 前端第一次进入 AI 助手时通常没有 conversationId。
        // 这里用 userId + 时间生成一个可读的会话 ID，并通过 SSE meta 事件返回给前端保存。
        // userId 为空时用 0 兜底，避免未登录或测试场景空指针。
        Long safeUserId = userId == null ? 0L : userId;
        return "user-" + safeUserId + "-" + LocalDateTime.now().format(FORMATTER);
    }
}
