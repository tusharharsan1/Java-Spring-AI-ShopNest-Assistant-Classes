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

    // TODO Part 3: POST /policies/index

    // TODO Part 4: POST /policies/search

    // TODO Part 5: POST /policies/ask

    @PostMapping("/policies/ask-with-advisor")
    public Answer askWithAdvisor(@RequestBody Question body) {
        return new Answer(policies.askWithAdvisor(body.message()));
    }
}
