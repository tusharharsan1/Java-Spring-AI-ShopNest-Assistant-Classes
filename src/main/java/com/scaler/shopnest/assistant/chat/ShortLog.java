// Class 6 (given): the logger from Class 3 with a short text, one line for every message. So we can read the loop.
package com.scaler.shopnest.assistant.chat;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.ToolResponseMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.core.Ordered;

class ShortLog {

    // LOWEST_PRECEDENCE - 1 puts it right before the model, so it sees every call of the loop.
    static SimpleLoggerAdvisor advisor() {
        return new SimpleLoggerAdvisor(ShortLog::request, ShortLog::response, Ordered.LOWEST_PRECEDENCE - 1);
    }

    // Everything we send to the model in this call
    private static String request(ChatClientRequest request) {
        return lines(request.prompt().getInstructions().stream().flatMap(ShortLog::read));
    }

    // What came back: a tool request, or an answer
    private static String response(ChatResponse response) {
        if (response == null || response.getResult() == null) {
            return "nothing";
        }
        return lines(read(response.getResult().getOutput()))
                + "\n    (" + response.getMetadata().getUsage().getPromptTokens() + " tokens in, "
                + response.getMetadata().getUsage().getCompletionTokens() + " out)";
    }

    private static Stream<String> read(Message message) {
        if (message instanceof ToolResponseMessage results) {
            return results.getResponses().stream().map(r -> "TOOL RESULT  " + r.name() + " " + r.responseData());
        }
        String text = message.getText() == null || message.getText().isBlank() ? null : message.getText();
        if (message instanceof AssistantMessage model) {
            return Stream.concat(Stream.ofNullable(text).map(t -> "MODEL SAYS   " + t),
                    model.getToolCalls().stream().map(c -> "MODEL ASKS   " + c.name() + " " + c.arguments()));
        }
        return Stream.of((message instanceof SystemMessage ? "RULES        " : "CUSTOMER     ") + text);
    }

    private static String lines(Stream<String> parts) {
        List<String> all = parts.map(p -> p.replace("\n", " ").strip()).toList();
        return all.stream().map(p -> "\n    " + (p.length() > 700 ? p.substring(0, 700) + "..." : p)).collect(Collectors.joining());
    }
}
