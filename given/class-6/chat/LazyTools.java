// Class 6 (given, for "Your turn"): the same two searches with lazy cards. Change only the words, not the Java.
package com.scaler.shopnest.assistant.chat;

import static org.springframework.http.HttpStatus.UNPROCESSABLE_CONTENT;

import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.scaler.shopnest.assistant.catalog.CatalogClient;
import com.scaler.shopnest.assistant.policy.PolicyService;

@RestController
public class LazyTools {

    record Question(String message) {}

    record Answer(String answer) {}

    private final CatalogClient catalog;
    private final PolicyService policies;
    private final ChatClient chat;

    LazyTools(CatalogClient catalog, PolicyService policies, ChatClient.Builder builder) {
        this.catalog = catalog;
        this.policies = policies;
        this.chat = builder.defaultSystem(AssistantService.RULES)
                .defaultTools(this)
                .defaultAdvisors(ShortLog.advisor())
                .build();
    }

    // The catalog
    @Tool(name = "search1", description = "Search")
    public List<ShopTools.Item> products(@ToolParam(description = "Text") String text) {
        String problem = new SearchCriteria(text, null).problem(); // the same check as in searchProducts
        if (problem != null) {
            throw new ResponseStatusException(UNPROCESSABLE_CONTENT, problem);
        }
        return catalog.search(text, null).stream()
                .map(p -> new ShopTools.Item(p.name(), p.category().name(), p.description(), p.price()))
                .toList();
    }

    // The shop rules
    @Tool(name = "search2", description = "Search")
    public List<ShopTools.Rule> rules(@ToolParam(description = "Text") String text) {
        return policies.search(text, false).stream()
                .map(d -> new ShopTools.Rule((String) d.getMetadata().get("file"), d.getText()))
                .toList();
    }

    // No memory here, so every message starts fresh.
    @PostMapping("/lazy/chat")
    Answer chat(@RequestBody Question body) {
        return new Answer(chat.prompt().user(body.message()).call().content());
    }
}
