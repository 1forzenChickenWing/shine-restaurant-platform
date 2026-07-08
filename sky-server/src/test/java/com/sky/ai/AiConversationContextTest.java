package com.sky.ai;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AiConversationContextTest {

    @Test
    void resolveConversationIdKeepsProvidedValue() {
        assertEquals("custom-session", AiConversationContext.resolveConversationId(3L, "custom-session"));
    }

    @Test
    void resolveConversationIdCreatesUserScopedValueWhenBlank() {
        String conversationId = AiConversationContext.resolveConversationId(3L, " ");

        assertTrue(conversationId.startsWith("user-3-"));
    }
}
