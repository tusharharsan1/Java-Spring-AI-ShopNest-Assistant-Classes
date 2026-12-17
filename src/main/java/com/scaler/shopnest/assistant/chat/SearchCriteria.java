// Class 2: the shape the model must answer in. Java checks it before using it.
package com.scaler.shopnest.assistant.chat;

import java.math.BigDecimal;

import org.jspecify.annotations.Nullable;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

public record SearchCriteria(
        @JsonPropertyDescription("One word that appears in the product name or description, like laptop, mouse or backpack. Empty when the message is not a shopping request")
        String query,
        @JsonPropertyDescription("Highest price in USD. Leave it out when the customer gave no budget")
        @Nullable BigDecimal maxPrice) { // Class 3: @Nullable, so the schema check allows "no budget"

    // null means "looks fine"
    public String problem() {
        if (query == null || query.isBlank()) {
            return "query is empty";
        }
        if (query.trim().contains(" ")) {
            return "query must be one word";
        }
        if (maxPrice != null && maxPrice.signum() <= 0) {
            return "maxPrice must be more than 0";
        }
        return null;
    }
}
