// Class 3 (given): a proposal changes nothing until the customer confirms it.
package com.scaler.shopnest.assistant.orders;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Proposal {

    public enum Action { PLACE_ORDER } // later classes add cancel and return

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @JsonIgnore
    private String userId;
    @Enumerated(EnumType.STRING)
    private Action action = Action.PLACE_ORDER;
    private String productId;
    private Integer quantity;
    private BigDecimal unitPrice;
    private UUID orderId;
    private String summary;
    private Instant expiresAt = Instant.now().plusSeconds(600);
    private boolean confirmed;
    // Two clicks on "confirm" at the same moment: only one wins.
    @Version
    @JsonIgnore
    private long version;
}
