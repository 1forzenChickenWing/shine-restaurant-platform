package com.sky.config;

import com.sky.tool.*;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.memory.repository.jdbc.JdbcChatMemoryRepository;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.ArrayList;
import java.util.List;

import static com.sky.constant.SystemConstant.CHAT_SYSTEM_PROMPT;

@Configuration
@RequiredArgsConstructor
public class CommonConfiguration {
    private final JdbcTemplate jdbcTemplate;

    @Bean
    public ChatMemory chatMemory() {
        // ChatMemory 用来保存多轮对话上下文。
        // 例如用户先说“两个人吃”，下一句说“不要辣”，AI 需要记住上一句的人数条件。
        // 这里使用 Spring AI 的 JDBC 仓库，把消息保存到 MySQL 的 SPRING_AI_CHAT_MEMORY 表。
        JdbcChatMemoryRepository chatMemoryRepository = JdbcChatMemoryRepository.builder()
                .jdbcTemplate(jdbcTemplate)
                .build();
        return MessageWindowChatMemory.builder()
                .chatMemoryRepository(chatMemoryRepository)
                .maxMessages(100)
                .build();
    }

    @Bean
    public ChatClient chatClient(OpenAiChatModel chatModel,
                                 ChatMemory chatMemory,
                                 STool... tools) {
        List<Advisor> advisors = new ArrayList<>();

        // SimpleLoggerAdvisor 会打印模型请求/响应的简要日志，方便开发时排查工具调用和 prompt 问题。
        advisors.add(new SimpleLoggerAdvisor());

        // MessageChatMemoryAdvisor 把上面的 ChatMemory 接进 ChatClient，
        // AiChatServiceImpl 会给每个用户会话传 conversationId，Advisor 根据这个 ID 读写上下文。
        advisors.add(MessageChatMemoryAdvisor.builder(chatMemory).build());

        return ChatClient.builder(chatModel)
                .defaultSystem(CHAT_SYSTEM_PROMPT)
                // 这里注册的是业务工具，不是 RAG。
                // 菜品、套餐、订单这类强动态数据通过工具实时查数据库，比放向量库更可靠。
                .defaultTools((Object[]) tools)
                .defaultAdvisors(advisors)
                .build();
    }
}
