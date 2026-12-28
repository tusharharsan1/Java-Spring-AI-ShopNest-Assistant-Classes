package com.scaler.shopnest.assistant.chat;

import static org.springframework.http.HttpStatus.UNPROCESSABLE_ENTITY;

import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.model.tool.ToolCallLimitExceededException;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import reactor.core.publisher.Flux;

@Service
public class AssistantService {

    static final String RULES = String.join("\n",
            "You are the ShopNest shopping assistant. Answer in a few short sentences.",
            "Only help with shopping at ShopNest. Politely refuse anything else."); // TODO (Part 2): facts only from the tools

    private final ChatClient chat;
    private final ChatClient plain; // Class 2

    public AssistantService(ChatClient.Builder builder, SessionService sessions, ShopTools tools) { // sessions: Class 3, tools: Class 6
        // Class 3: prints every request we send to the model, and every answer.
        // It is last in the line of advisors, right before the model, so it also sees the extra calls
        // that validateSchema() makes. Class 6: a shorter text, and it sees every step of the tool loop.
        SimpleLoggerAdvisor logger = ShortLog.advisor();

        // Class 2: same model, no shop rules. Its only job is to turn words into data.
        this.plain = builder.clone()
                .defaultAdvisors(logger) // Class 3
                .build();

        this.chat = builder.defaultSystem(RULES)
                // TODO (Part 2): the model may ask for our tools
                .defaultAdvisors(SessionAdvisors.builder(sessions).build()) // Class 3: memory, adds the earlier messages of this chat to every call
                .defaultAdvisors(logger)                                    // Class 3
                .build();
    }

    // userId, conversationId: Class 3. staff: Class 6
    public String ask(String userId, boolean staff, String conversationId, String message) {
        return prompt(userId, staff, conversationId, message).call().content(); // TODO (Part 5)
    }

    // Class 6: the same prompt, but the words arrive while the model is still writing.
    public Flux<String> stream(String userId, boolean staff, String conversationId, String message) {
        return Flux.empty(); // TODO (Part 7)
    }

    // Class 6: the customer sees every step while it is running, and then the whole answer.
    public Flux<Map<String, String>> steps(String userId, boolean staff, String conversationId, String message) {
        return Flux.create(out -> {
            ShopTools.Steps steps = step -> out.next(Map.of("step", step));
            steps.show("Let me look into that...");
            ChatResponse reply = prompt(userId, staff, conversationId, message)
                    .toolContext(Map.of("steps", steps)) // one more thing in the bag
                    .call().chatResponse();
            out.next(Map.of("answer", text(reply)));
            out.complete();
        });
    }

    private ChatClient.ChatClientRequestSpec prompt(String userId, boolean staff, String conversationId, String message) {
        // Class 3: the user id goes first, because two customers can both name a chat "laptop-hunt".
        String chatKey = userId + ":" + conversationId;
        return chat.prompt()
                .user(message)
                .advisors(SessionAdvisors.session(chatKey)); // Class 3: which chat to remember
                // TODO (Part 3): who is chatting, for our tools only
    }

    // >>> Class 6
    private String text(ChatResponse reply) {
        if (reply.getResult() == null) { // in a stream, the last piece can hold only the token numbers
            return null;
        }
        // TODO (Part 5): did the loop reach the limit?
        return reply.getResult().getOutput().getText();
    }
    // <<< Class 6

    // >>> Class 2
    public SearchCriteria extract(String message) {
        String request = "Turn this shopping request into search criteria: " + message;
        SearchCriteria criteria = fill(request);
        // >>> Class 3: our own rules said no. Try once more, and tell the model what was wrong.
        if (criteria.problem() != null) {
            criteria = fill(request + "\nYour last answer was wrong: " + criteria.problem());
        }
        // <<< Class 3
        if (criteria.problem() != null) {
            throw new ResponseStatusException(UNPROCESSABLE_ENTITY, "Could not understand the request: " + criteria.problem());
        }
        return criteria;
    }

    // The model fills our record.
    private SearchCriteria fill(String request) {
        return plain.prompt()
                .user(request)
                .call()
                // Class 3: validateSchema() checks the JSON against our record.
                // If it does not fit, Spring AI asks the model again by itself, up to 3 more times.
                .entity(SearchCriteria.class, spec -> spec.validateSchema());
    }
    // <<< Class 2
}
