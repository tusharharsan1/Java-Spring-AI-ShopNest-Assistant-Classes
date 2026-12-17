// Class 3 (given as a starter): the safe confirmation. Java checks everything again before anything changes.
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
        // >>> The checks (typed in class). Replace the two lines below with the four checks:
        // 1. Only Asha can confirm Asha's proposal. For anyone else it does not exist (404).
        // 2. A second click gives back the same order, not a new one.
        // 3. A proposal is good for 10 minutes (410).
        // 4. The price must still be the price Asha saw (409).
        Proposal proposal = proposals.findById(proposalId).orElseThrow();
        CatalogClient.Product product = catalog.get(proposal.getProductId());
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
