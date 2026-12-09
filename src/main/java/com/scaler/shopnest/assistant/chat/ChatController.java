package com.scaler.shopnest.assistant.chat;

import java.util.List;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.scaler.shopnest.assistant.catalog.CatalogClient;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class ChatController {

    private final AssistantService assistant;
    private final CatalogClient catalog; // Class 2

    record ChatRequest(String message) {}

    record ChatReply(String answer) {}

    @PostMapping("/chat")
    public ChatReply chat(@RequestBody ChatRequest body) {
        return new ChatReply(assistant.ask(body.message()));
    }

    // >>> Class 2
    record Found(SearchCriteria criteria, List<CatalogClient.Product> products) {}

    // Messy words in, checked criteria and real products out.
    @PostMapping("/find")
    public Found find(@RequestBody ChatRequest body) {
        SearchCriteria criteria = assistant.extract(body.message());
        return new Found(criteria, catalog.search(criteria.query(), criteria.maxPrice()));
    }
    // <<< Class 2
}
