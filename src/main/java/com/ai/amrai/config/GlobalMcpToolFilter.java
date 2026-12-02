package com.ai.amrai.config;

import io.modelcontextprotocol.spec.McpSchema;
import org.springframework.ai.mcp.McpConnectionInfo;
import org.springframework.ai.mcp.McpToolFilter;
import org.springframework.stereotype.Component;

@Component
public class GlobalMcpToolFilter implements McpToolFilter {

    @Override
    public boolean test(McpConnectionInfo connectionInfo,
                        McpSchema.Tool tool) {

        String serverName = connectionInfo
                .initializeResult()
                .serverInfo()
                .name();

        String toolName = tool.name();

        return !toolName.equals("deleteNote");
    }
}