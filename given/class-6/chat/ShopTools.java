// Class 6 (given, a starter): what the model may ask for. Java checks every request, and decides whose data it is.
package com.scaler.shopnest.assistant.chat;

import static org.springframework.http.HttpStatus.UNPROCESSABLE_CONTENT;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import com.scaler.shopnest.assistant.catalog.CatalogClient;
import com.scaler.shopnest.assistant.orders.Order;
import com.scaler.shopnest.assistant.orders.OrderRepo;
import com.scaler.shopnest.assistant.policy.PolicyService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ShopTools {

    private final CatalogClient catalog;
    private final OrderRepo orders;
    private final PolicyService policies;

    // Only what the model needs. Everything in these records is sent to the model, and we pay for it.
    record Item(String name, String category, String description, BigDecimal price) {}

    record MyOrder(String product, int quantity, BigDecimal unitPrice, Order.Status status) {}

    record Rule(String file, String text) {}

    // Java can put one of these into the tool context, to hear which tool is running.
    interface Steps {
        void show(String step);
    }

    // TODO (Part 2): searchProducts

    // TODO (Part 3): myOrders

    // TODO (Part 4): searchPolicies

    // Our own words for the customer. Never the inputs, the results or an error.
    private void tell(ToolContext context, String step) {
        if (context.getContext().get("steps") instanceof Steps steps) { // only /chat/steps puts it there
            steps.show(step);
        }
    }
}
