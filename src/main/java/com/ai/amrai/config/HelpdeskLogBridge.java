package com.ai.amrai.config;

import org.springframework.ai.mcp.annotation.McpLogging;
import org.springframework.stereotype.Component;
import io.modelcontextprotocol.spec.McpSchema.LoggingLevel;
import org.springframework.ai.mcp.annotation.McpLogging;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.mcp.annotation.McpLogging;
import org.springframework.stereotype.Component;

@Component
public class HelpdeskLogBridge {
    private static final Logger log =
            LoggerFactory.getLogger(HelpdeskLogBridge.class);

    @McpLogging(clients = "notes-server")
    public void onServerLog(
            LoggingLevel level,
            String logger,
            String data) {

        log.info("[{}] [{}] {}", level, logger, data);
    }
}