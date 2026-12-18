// Class 4: one endpoint for each step, so we can look at each step on its own.
package com.scaler.shopnest.assistant.policy;

import java.io.IOException;
import java.util.List;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class PolicyController {

    private final PolicyService policies;

    record Question(String message) {}

    record Indexed(int pieces) {}

    record Match(String file, Double score, String text) {}

    record Answer(String answer) {}

    // Known limit: any signed-in user can call this. In a real shop only staff should.
    @PostMapping("/policies/index")
    public Indexed index() throws IOException {
        return new Indexed(policies.index());
    }

    // Only the search. The chat model is not called here.
    @PostMapping("/policies/search")
    public List<Match> search(@RequestBody Question body) {
        return policies.search(body.message()).stream()
                .map(d -> new Match((String) d.getMetadata().get("file"), d.getScore(), d.getText()))
                .toList();
    }

    @PostMapping("/policies/ask")
    public Answer ask(@RequestBody Question body) {
        return new Answer(policies.ask(body.message()));
    }

    @PostMapping("/policies/ask-with-advisor")
    public Answer askWithAdvisor(@RequestBody Question body) {
        return new Answer(policies.askWithAdvisor(body.message()));
    }
}
