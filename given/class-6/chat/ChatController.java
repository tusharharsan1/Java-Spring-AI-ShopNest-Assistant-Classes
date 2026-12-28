package com.scaler.shopnest.assistant.chat;

import static org.springframework.http.HttpStatus.BAD_REQUEST;

import java.util.List;
import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.scaler.shopnest.assistant.catalog.CatalogClient;
import com.scaler.shopnest.assistant.policy.PolicyController;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;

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
        needChatId(body);
        return new ChatReply(assistant.ask(jwt.getSubject(), PolicyController.isStaff(jwt), body.conversationId(), body.message()));
    }

    // Class 6: one small event for every piece of the answer.
    @PostMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ChatReply> stream(@AuthenticationPrincipal Jwt jwt, @RequestBody ChatRequest body) {
        needChatId(body);
        return assistant.stream(jwt.getSubject(), PolicyController.isStaff(jwt), body.conversationId(), body.message())
                .map(ChatReply::new)
                .subscribeOn(Schedulers.boundedElastic()); // without this, all the pieces arrive together at the end
    }

    // Class 6: first one small event for every step, and then the whole answer.
    @PostMapping(value = "/chat/steps", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<Map<String, String>> steps(@AuthenticationPrincipal Jwt jwt, @RequestBody ChatRequest body) {
        needChatId(body);
        return assistant.steps(jwt.getSubject(), PolicyController.isStaff(jwt), body.conversationId(), body.message())
                .subscribeOn(Schedulers.boundedElastic(), false); // without "false", a step can wait until the answer is there
    }

    // Class 3: memory needs to know which chat this message belongs to.
    private void needChatId(ChatRequest body) {
        if (body.conversationId() == null || body.conversationId().isBlank()) {
            throw new ResponseStatusException(BAD_REQUEST, "conversationId is required");
        }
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
