// Class 6: what the model may ask for. Java checks every request, and decides whose data it is.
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

    @Tool(description = "Search the ShopNest catalog. Returns up to 5 products, cheapest first.")
    public List<Item> searchProducts(
            @ToolParam(description = "One word, like laptop or mouse") String query,
            @ToolParam(description = "Highest price in USD. Leave it out when the customer gave no budget", required = false) BigDecimal maxPrice,
            ToolContext context) {
        tell(context, "Searching our products...");
        String problem = new SearchCriteria(query, maxPrice).problem(); // the same check as in Class 2
        if (problem != null) {
            throw new ResponseStatusException(UNPROCESSABLE_CONTENT, problem);
        }
        return catalog.search(query, maxPrice).stream()
                .map(p -> new Item(p.name(), p.category().name(), p.description(), p.price()))
                .toList();
    }

    // No field for a customer. The id comes from the signed token, and the model never sees it.
    @Tool(description = "List the orders of the customer who is chatting, with price and payment status.")
    public List<MyOrder> myOrders(ToolContext context) {
        tell(context, "Looking at your orders...");
        return orders.findByUserId((String) context.getContext().get("userId")).stream()
                .map(o -> new MyOrder(o.getProductName(), o.getQuantity(), o.getUnitPrice(), o.getStatus()))
                .toList();
    }

    @Tool(description = "Search the shop rules about returns, delivery, warranty and payment.")
    public List<Rule> searchPolicies(
            @ToolParam(description = "One full question, like: How many days do I have to return a mouse?") String question,
            ToolContext context) {
        tell(context, "Reading our shop rules...");
        return policies.search(question, (boolean) context.getContext().get("staff")).stream()
                .map(d -> new Rule((String) d.getMetadata().get("file"), d.getText()))
                .toList();
    }

    // Our own words for the customer. Never the inputs, the results or an error.
    private void tell(ToolContext context, String step) {
        if (context.getContext().get("steps") instanceof Steps steps) { // only /chat/steps puts it there
            steps.show(step);
        }
    }
}
