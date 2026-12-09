package com.scaler.shopnest.assistant.chat;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class AssistantService {

    static final String RULES = String.join("\n",
            "You are the ShopNest shopping assistant. Answer in a few short sentences.",
            "Only help with shopping at ShopNest. Politely refuse anything else.");

    private final ChatClient chat;

    public AssistantService(ChatClient.Builder builder) {
        this.chat = builder.defaultSystem(RULES).build();
    }

    public String ask(String message) {
        return chat.prompt()
                .user(message)
                .call()
                .content();
    }
}
