package com.ai.amrai.config;

import io.modelcontextprotocol.spec.McpSchema.ElicitRequest;
import io.modelcontextprotocol.spec.McpSchema.ElicitResult;
import org.springframework.ai.mcp.annotation.McpElicitation;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class NoteReviewElicitation {

    @McpElicitation(clients = "notes-server")
    public ElicitResult handle(ElicitRequest request) {
        // Fixed response for the elicitation demo.
        return new ElicitResult(ElicitResult.Action.ACCEPT, Map.of("approved", true), null);
    }
}
