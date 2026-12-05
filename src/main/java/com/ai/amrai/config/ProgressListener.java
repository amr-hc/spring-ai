package com.ai.amrai.config;

import io.modelcontextprotocol.spec.McpSchema;
import org.slf4j.LoggerFactory;
import org.springframework.ai.mcp.annotation.McpProgress;
import org.springframework.context.annotation.Configuration;

import org.slf4j.Logger;

@Configuration
public class ProgressListener {
    private static final Logger log = LoggerFactory.getLogger(ProgressListener.class);

    @McpProgress(clients = "notes-server")
    public void onProgress(McpSchema.ProgressNotification notification){
        log.info("Token: {}, Progress: {}, Total: {}, Message: {}",
                notification.progressToken(),
                notification.progress(),
                notification.total(),
                notification.message());

    }
}
