// Class 3: the money rules, checked with no database, no catalog and no model.
package com.scaler.shopnest.assistant.orders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import com.scaler.shopnest.assistant.catalog.CatalogClient;
import com.scaler.shopnest.assistant.catalog.CatalogClient.Product;

class ProposalServiceTest {

    // Fakes: no database, no catalog service and no model.
    ProposalRepo proposals = mock(ProposalRepo.class);
    OrderRepo orders = mock(OrderRepo.class);
    CatalogClient catalog = mock(CatalogClient.class);
    ProposalService service = new ProposalService(proposals, orders, catalog);

    Product laptop(String price) {
        return new Product("p1", "Lenovo IdeaPad Slim 3", "", new BigDecimal(price), "", null);
    }

    @Test
    void quantityOutsideOneToTenIsRefused() {
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.proposeOrder("asha", "p1", 50));
        assertEquals(400, error.getStatusCode().value());
    }

    @Test
    void aChangedPriceStopsTheOrder() {
        // Asha gets a proposal at 549.
        when(catalog.get("p1")).thenReturn(laptop("549.00"));
        when(proposals.save(any())).thenAnswer(call -> call.getArgument(0)); // save() gives back what it got
        Proposal proposal = service.proposeOrder("asha", "p1", 1);
        assertEquals("Buy 1 x Lenovo IdeaPad Slim 3 at 549.00 USD each", proposal.getSummary());

        // Then the shop changes the price to 599, and Asha clicks confirm.
        UUID id = UUID.randomUUID();
        when(proposals.findByIdAndUserId(id, "asha")).thenReturn(Optional.of(proposal));
        when(catalog.get("p1")).thenReturn(laptop("599.00"));
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.confirm("asha", id));
        assertEquals(409, error.getStatusCode().value());
    }

    @Test
    void anotherCustomersProposalIsNotFound() {
        UUID id = UUID.randomUUID();
        when(proposals.findByIdAndUserId(id, "ravi")).thenReturn(Optional.empty()); // it belongs to Asha, not Ravi
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.confirm("ravi", id));
        assertEquals(404, error.getStatusCode().value());
    }

    // Your turn: a proposal older than 10 minutes cannot be confirmed, and no order is saved.
    @Test
    void anExpiredProposalCannotBeConfirmed() {
        Proposal proposal = new Proposal();
        proposal.setExpiresAt(Instant.now().minusSeconds(1)); // expired one second ago
        UUID id = UUID.randomUUID();
        when(proposals.findByIdAndUserId(id, "asha")).thenReturn(Optional.of(proposal));

        // 1. confirm answers 410
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.confirm("asha", id));
        assertEquals(410, error.getStatusCode().value());

        // 2. no order was saved
        verify(orders, never()).save(any());
    }
}
