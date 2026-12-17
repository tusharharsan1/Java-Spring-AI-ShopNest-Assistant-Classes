package com.scaler.shopnest.assistant.chat;

import static org.springframework.http.HttpStatus.BAD_REQUEST;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.scaler.shopnest.assistant.catalog.CatalogClient;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class ChatController {

    private final AssistantService assistant;
    private final CatalogClient catalog; // Class 2

    record ChatRequest(String conversationId, String message) {} // conversationId: Class 3

    record ChatReply(String answer) {}

    record Question(String message) {} // Class 3: /find needs no chat id, so it gets its own small body

    @PostMapping("/chat")
    public ChatReply chat(@AuthenticationPrincipal Jwt jwt, @RequestBody ChatRequest body) { // jwt: Class 3
        // Class 3: memory needs to know which chat this message belongs to.
        if (body.conversationId() == null || body.conversationId().isBlank()) {
            throw new ResponseStatusException(BAD_REQUEST, "conversationId is required");
        }
        return new ChatReply(assistant.ask(jwt.getSubject(), body.conversationId(), body.message()));
    }

    // >>> Class 2
    record Found(SearchCriteria criteria, List<CatalogClient.Product> products) {}

    // Messy words in, checked criteria and real products out.
    @PostMapping("/find")
    public Found find(@RequestBody Question body) {
        SearchCriteria criteria = assistant.extract(body.message());
        return new Found(criteria, catalog.search(criteria.query(), criteria.maxPrice()));
    }
    // <<< Class 2
}
