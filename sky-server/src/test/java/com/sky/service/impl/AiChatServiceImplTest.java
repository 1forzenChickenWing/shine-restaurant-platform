package com.sky.service.impl;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AiChatServiceImplTest {

    @Test
    void stringSseEventsUseUtf8TextPlainMediaType() {
        MediaType mediaType = AiChatServiceImpl.eventMediaType("中文回复");

        assertEquals("text", mediaType.getType());
        assertEquals("plain", mediaType.getSubtype());
        assertEquals(StandardCharsets.UTF_8, mediaType.getCharset());
    }

    @Test
    void objectSseEventsUseJsonMediaType() {
        assertEquals(MediaType.APPLICATION_JSON, AiChatServiceImpl.eventMediaType(new Object()));
    }
}
