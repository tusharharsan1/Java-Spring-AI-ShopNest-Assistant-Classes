// Class 6 (given, a starter): what the model reads when a tool fails. One place for all tools.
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
            // TODO (Part 5). Until then the model reads the message of the Java exception.
            // Spring AI does the same when we write nothing.
            return e.getCause().getMessage();
        };
    }
}
