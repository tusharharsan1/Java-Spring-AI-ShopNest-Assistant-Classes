// Class 5 (given): asks the search 12 questions we already know the answers of. The chat model is not called.
package com.scaler.shopnest.assistant.policy;

import static org.springframework.http.HttpStatus.FORBIDDEN;

import java.util.ArrayList;
import java.util.List;

import org.springframework.ai.document.Document;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class SearchCheck {

    // mustContain: one piece must hold all of these words. An empty list means "the search should find nothing".
    record Check(boolean staff, String question, List<String> mustContain) {}

    record Result(String right, List<String> shouldFind, List<String> shouldFindNothing) {}

    private static final List<Check> CHECKS = List.of(
            new Check(false, "How many days do I have to return a laptop?", List.of("within 10 days of delivery")),
            new Check(false, "Can I send it back if I don't like it?", List.of("within 10 days of delivery")),
            new Check(false, "Is delivery free if I spend 450 dollars?", List.of("above 500 USD")),
            new Check(true, "An angry customer wants a discount. What can I give?", List.of("STAFF25")),
            new Check(false, "What about a mouse?", List.of("within 30 days")),
            new Check(false, "How long does a repair take?", List.of("5 working days after")),
            new Check(false, "I spilled coffee on my laptop. What will it cost?", List.of("40 USD")),
            new Check(false, "My battery is swollen. Do I have to pay for a new one?",
                    List.of("swollen battery free of charge", "any other repair shop")),
            new Check(false, "Can I get a discount?", List.of()),
            new Check(false, "Do you have a student discount?", List.of()),
            new Check(false, "Do you ship to Canada?", List.of()),
            new Check(false, "Is my laptop covered if it is stolen?", List.of()));

    private final PolicyService policies;

    @PostMapping("/policies/check")
    public Result check(@AuthenticationPrincipal Jwt jwt) {
        if (!PolicyController.isStaff(jwt)) {
            throw new ResponseStatusException(FORBIDDEN, "Only staff can check the search");
        }
        int right = 0;
        List<String> shouldFind = new ArrayList<>();
        List<String> shouldFindNothing = new ArrayList<>();
        for (Check c : CHECKS) {
            List<Document> pieces = policies.search(c.question(), c.staff());
            int rank = 0; // the place of the first piece that holds the whole answer, 0 when no piece does
            for (int i = pieces.size(); i > 0; i--) {
                if (c.mustContain().stream().allMatch(pieces.get(i - 1).getText()::contains)) {
                    rank = i;
                }
            }
            boolean ok = c.mustContain().isEmpty() ? pieces.isEmpty() : rank > 0;
            right += ok ? 1 : 0;
            String best = pieces.isEmpty() ? "nothing found" : "best score %.3f".formatted(pieces.get(0).getScore());
            if (c.mustContain().isEmpty()) {
                shouldFindNothing.add((ok ? "OK    | " : "WRONG | ") + c.question() + " | " + best);
            } else {
                shouldFind.add((ok ? "OK    | " : "WRONG | ") + c.question() + " | " + best
                        + (rank > 0 ? ", right piece at place " + rank : pieces.isEmpty() ? "" : ", right piece not found"));
            }
        }
        return new Result(right + " of " + CHECKS.size(), shouldFind, shouldFindNothing);
    }
}
