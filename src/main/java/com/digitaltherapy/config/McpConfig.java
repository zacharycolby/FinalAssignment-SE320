package com.digitaltherapy.config;

import org.springframework.context.annotation.Configuration;

/**
 * MCP tool registration for Spring AI 1.0.0 GA.
 * Tools are registered via @Tool-annotated methods on TherapyMcpServer (@Component).
 * Spring AI GA auto-detects these via ToolCallbackProvider scanning.
 * Resources and prompts are registered as List<> beans in McpResourcesAndPrompts.
 * No manual registration needed here.
 */
@Configuration
public class McpConfig {
    // Spring AI 1.0.0 GA MCP server autoconfiguration automatically discovers:
    //   - @Tool-annotated beans (TherapyMcpServer)
    //   - List<McpServerFeatures.SyncResourceSpecification> beans (McpResourcesAndPrompts)
    //   - List<McpServerFeatures.SyncPromptSpecification> beans (McpResourcesAndPrompts)
}
