// Class 2 (given): the assistant reads products from the catalog service. The model never makes up a product or a price.
package com.scaler.shopnest.assistant.catalog;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class CatalogClient {

    // The whole product, with its picture and category, so an app can show it as a card.
    public record Product(String id, String name, String description, BigDecimal price, String imageUrl, Category category) {}

    public record Category(String name) {}

    record Page(List<Product> content) {}

    private final RestClient http;

    public CatalogClient(RestClient.Builder builder, @Value("${shopnest.catalog-url}") String url) {
        this.http = builder.baseUrl(url).build();
    }

    // The five cheapest matches. The catalog does the search, we only pass the two fields on.
    public List<Product> search(String query, BigDecimal maxPrice) {
        log.info("CATALOG CALL query={} maxPrice={}", query, maxPrice); // Class 6
        Page page = http.get()
                .uri(b -> b.path("/products/search")
                        .queryParam("query", query)
                        .queryParamIfPresent("maxPrice", Optional.ofNullable(maxPrice))
                        .queryParam("size", 5)
                        .queryParam("sortBy", "price")
                        .build())
                .retrieve()
                .body(Page.class);
        return page == null ? List.of() : page.content();
    }

    // >>> Class 3
    public Product get(String id) {
        return http.get().uri("/products/{id}", id).retrieve().body(Product.class);
    }
    // <<< Class 3
}
