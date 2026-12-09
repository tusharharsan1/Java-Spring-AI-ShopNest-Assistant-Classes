package com.scaler.shopnest.assistant.chat;

import static org.springframework.http.HttpStatus.UNPROCESSABLE_ENTITY;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AssistantService {

    static final String RULES = String.join("\n",
            "You are the ShopNest shopping assistant. Answer in a few short sentences.",
            "Only help with shopping at ShopNest. Politely refuse anything else.");

    private final ChatClient chat;
    private final ChatClient plain; // Class 2

    public AssistantService(ChatClient.Builder builder) {
        this.plain = builder.clone().build(); // Class 2: same model, no shop rules. Its only job is to turn words into data.
        this.chat = builder.defaultSystem(RULES).build();
    }

    public String ask(String message) {
        return chat.prompt()
                .user(message)
                .call()
                .content();
    }

    // >>> Class 2
    public SearchCriteria extract(String message) {
        SearchCriteria criteria = plain.prompt()
                .user("Turn this shopping request into search criteria: " + message)
                .call()
                .entity(SearchCriteria.class);
        if (criteria.problem() != null) {
            throw new ResponseStatusException(UNPROCESSABLE_ENTITY, "Could not understand the request: " + criteria.problem());
        }
        return criteria;
    }
    // <<< Class 2
}
