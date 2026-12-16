package com.ai.amrai.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.Timeout;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.test.context.TestPropertySource;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.model.ChatModel;

import org.springframework.ai.chat.evaluation.RelevancyEvaluator;
import org.springframework.ai.evaluation.EvaluationRequest;
import org.springframework.ai.evaluation.EvaluationResponse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
@SpringBootTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestPropertySource(properties = {
        "tavily.api-key=${TAVILY_API_KEY:}",
        "logging.level.org.springframework.ai=DEBUG",
        "spring.ai.mcp.client.enabled=false"
})
public class SpringAiApplicationTests {

    // MCP client is disabled above, so supply an empty tool provider in its place.
    @TestConfiguration
    static class NoMcpToolsConfig {
        @Bean
        ToolCallbackProvider toolCallbackProvider() {
            return () -> new ToolCallback[0];
        }
    }

    @Autowired
    private AiController aiController;

    @Autowired
    private ChatModel chatModel;

    private ChatClient chatClient;

    private RelevancyEvaluator relevancyEvaluator;


    @BeforeEach
    void setup() {

        ChatClient.Builder builder = ChatClient
                .builder(chatModel)
                .defaultAdvisors(new SimpleLoggerAdvisor());

        this.chatClient = builder.build();

        this.relevancyEvaluator =
                new RelevancyEvaluator(builder);
    }


    @Test
    @DisplayName("Should return relevant response")
    @Timeout(30)
    void evaluateChatControllerResponseRelevancy() {

        String question = "What is the capital of India?";

        String aiResponse = String.join("", aiController.message(question, "Amr").collectList().block());

        EvaluationRequest request =
                new EvaluationRequest(question, aiResponse);

        EvaluationResponse response =
                relevancyEvaluator.evaluate(request);

        assertAll(
                () -> assertThat(aiResponse).isNotBlank(),
                () -> assertThat(response.isPass()).isTrue(),
                () -> assertThat(response.getScore())
                        .isGreaterThan(0.7f)
        );
    }





}
