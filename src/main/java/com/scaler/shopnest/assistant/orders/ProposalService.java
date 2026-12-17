// Class 3: the safe confirmation. Java checks everything again before anything changes.
package com.scaler.shopnest.assistant.orders;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.GONE;
import static org.springframework.http.HttpStatus.NOT_FOUND;

import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.scaler.shopnest.assistant.catalog.CatalogClient;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProposalService {

    private final ProposalRepo proposals;
    private final OrderRepo orders;
    private final CatalogClient catalog;

    // Asha picked a product. Java writes down what she would buy, at today's catalog price.
    // Nothing is bought yet.
    public Proposal proposeOrder(String userId, String productId, int quantity) {
        if (quantity < 1 || quantity > 10) {
            throw new ResponseStatusException(BAD_REQUEST, "Quantity must be between 1 and 10");
        }
        CatalogClient.Product product = catalog.get(productId); // the price comes from the catalog, never from the model
        Proposal proposal = new Proposal();
        proposal.setUserId(userId);
        proposal.setProductId(productId);
        proposal.setQuantity(quantity);
        proposal.setUnitPrice(product.price());
        proposal.setSummary("Buy %d x %s at %s USD each".formatted(quantity, product.name(), product.price()));
        return proposals.save(proposal);
    }

    // Asha clicked "confirm". Java checks everything again, and only then creates the order.
    @Transactional
    public Order confirm(String userId, UUID proposalId) {
        // >>> The checks (typed in class)
        // 1. Only Asha can confirm Asha's proposal. For anyone else it does not exist.
        Proposal proposal = proposals.findByIdAndUserId(proposalId, userId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "No such proposal"));

        // 2. A second click gives back the same order, not a new one.
        if (proposal.isConfirmed()) {
            return orders.findById(proposal.getOrderId()).orElseThrow();
        }

        // 3. A proposal is good for 10 minutes.
        if (proposal.getExpiresAt().isBefore(Instant.now())) {
            throw new ResponseStatusException(GONE, "This proposal expired. Ask again.");
        }

        // 4. The price must still be the price Asha saw.
        CatalogClient.Product product = catalog.get(proposal.getProductId());
        if (product.price().compareTo(proposal.getUnitPrice()) != 0) {
            throw new ResponseStatusException(CONFLICT, "The price changed. Ask again for a new proposal.");
        }
        // <<< The checks

        // Every check passed: create the order, and mark the proposal as used.
        Order order = new Order();
        order.setUserId(userId);
        order.setProductId(proposal.getProductId());
        order.setProductName(product.name());
        order.setUnitPrice(product.price());
        order.setQuantity(proposal.getQuantity());
        orders.save(order);

        proposal.setOrderId(order.getId());
        proposal.setConfirmed(true); // saved when the method ends, because of @Transactional
        return order;
    }
}
