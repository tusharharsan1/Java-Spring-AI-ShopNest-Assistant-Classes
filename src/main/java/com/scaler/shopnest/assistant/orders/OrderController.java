// Class 3: the customer, not the model, confirms.
package com.scaler.shopnest.assistant.orders;

import static org.springframework.http.HttpStatus.CONFLICT;

import java.util.UUID;

import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.ProblemDetail;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class OrderController {

    private final ProposalService proposals;

    record NewProposal(String productId, int quantity) {}

    // The customer picked a product from /find. Java makes the proposal with the catalog price.
    @PostMapping("/proposals")
    public Proposal propose(@AuthenticationPrincipal Jwt jwt, @RequestBody NewProposal body) {
        return proposals.proposeOrder(jwt.getSubject(), body.productId(), body.quantity());
    }

    @PostMapping("/proposals/{id}/confirm")
    public Order confirm(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return proposals.confirm(jwt.getSubject(), id);
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    ProblemDetail changedAtTheSameMoment() {
        return ProblemDetail.forStatusAndDetail(CONFLICT, "Someone changed this at the same moment. Try again.");
    }
}
