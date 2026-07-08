package com.sky.config;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SseEmitterEncodingTest {

    @Test
    void webMvcConfigurationMakesSseStringEventsUtf8() throws Exception {
        List<HttpMessageConverter<?>> converters = new ArrayList<>();
        converters.add(new StringHttpMessageConverter());
        new WebMvcConfiguration().extendMessageConverters(converters);
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new ProbeController())
                .setMessageConverters(converters.toArray(HttpMessageConverter[]::new))
                .build();

        MvcResult result = mockMvc.perform(get("/probe").accept(MediaType.TEXT_EVENT_STREAM))
                .andExpect(request().asyncStarted())
                .andReturn();

        byte[] bytes = mockMvc.perform(asyncDispatch(result))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsByteArray();
        String body = new String(bytes, StandardCharsets.UTF_8);

        assertTrue(body.contains("data:\u4f60\u597d"), body);
    }

    @RestController
    static class ProbeController {

        @GetMapping(value = "/probe", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
        SseEmitter probe() throws Exception {
            SseEmitter emitter = new SseEmitter();
            emitter.send(SseEmitter.event()
                    .name("message")
                    .data("\u4f60\u597d", new MediaType("text", "plain", StandardCharsets.UTF_8)));
            emitter.complete();
            return emitter;
        }
    }
}
