package com.ai.amrai.config;
import io.modelcontextprotocol.spec.McpSchema;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.mcp.annotation.McpSampling;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class SamplingProvider {

    private final ChatModel chatModel;

    public SamplingProvider(ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    @McpSampling(clients = "notes-server")
    public McpSchema.CreateMessageResult handleSampling(
            McpSchema.CreateMessageRequest request) {

        List<Message> messages = new ArrayList<>();

        // System Prompt
        if (request.systemPrompt() != null
                && !request.systemPrompt().isBlank()) {

            messages.add(
                    new SystemMessage(request.systemPrompt())
            );
        }

        // User Messages
        request.messages().stream()
                .filter(m -> m.role() == McpSchema.Role.USER)
                .filter(m -> m.content() instanceof McpSchema.TextContent)
                .map(m -> (McpSchema.TextContent) m.content())
                .map(McpSchema.TextContent::text)
                .map(UserMessage::new)
                .forEach(messages::add);

        // Call LLM
        ChatResponse response = chatModel.call(new Prompt(messages));

        // Return response to MCP Server
        return McpSchema.CreateMessageResult.builder()
                .role(McpSchema.Role.ASSISTANT)
                .content(new McpSchema.TextContent(
                        response.getResult().getOutput().getText()
                ))
                .model(response.getMetadata().getModel())
                .build();
    }
}