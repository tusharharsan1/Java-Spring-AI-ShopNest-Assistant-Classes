// Class 3 (given)
package com.scaler.shopnest.assistant.orders;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ProposalRepo extends JpaRepository<Proposal, UUID> {
    Optional<Proposal> findByIdAndUserId(UUID id, String userId);
}
