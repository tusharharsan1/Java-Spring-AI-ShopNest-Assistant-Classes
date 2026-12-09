package com.scaler.shopnest.assistant.chat;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class ChatController {

    private final AssistantService assistant;

    record ChatRequest(String message) {}

    record ChatReply(String answer) {}

    @PostMapping("/chat")
    public ChatReply chat(@RequestBody ChatRequest body) {
        return new ChatReply(assistant.ask(body.message()));
    }
}
