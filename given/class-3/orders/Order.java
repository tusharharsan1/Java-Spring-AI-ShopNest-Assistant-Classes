// Class 3 (given): an order. Java creates it after the customer confirms. The model never creates one.
package com.scaler.shopnest.assistant.orders;

import java.math.BigDecimal;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "orders")
@Getter
@Setter
public class Order {

    public enum Status { AWAITING_PAYMENT } // later classes add PAID, SHIPPED and more

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @JsonIgnore
    private String userId;
    private String productId;
    private String productName;
    private BigDecimal unitPrice;
    private int quantity;
    @Enumerated(EnumType.STRING)
    private Status status = Status.AWAITING_PAYMENT;
}
