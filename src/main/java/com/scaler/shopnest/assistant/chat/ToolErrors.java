// Class 6: what the model reads when a tool fails. One place for all tools.
package com.scaler.shopnest.assistant.chat;

import org.springframework.ai.tool.execution.ToolExecutionExceptionProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.server.ResponseStatusException;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Configuration
public class ToolErrors {

    @Bean
    ToolExecutionExceptionProcessor safeToolErrors() {
        return e -> {
            // Our rule: a ResponseStatusException only carries sentences that a customer may read.
            if (e.getCause() instanceof ResponseStatusException ours) {
                return ours.getReason();
            }
            log.error("Tool {} failed", e.getToolDefinition().name(), e.getCause()); // the details are for us
            return "This tool is not available right now, so the answer is not known.";
        };
    }
}
