// Class 3 (given)
package com.scaler.shopnest.assistant.orders;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepo extends JpaRepository<Order, UUID> {

    List<Order> findByUserId(String userId); // Class 6
}
