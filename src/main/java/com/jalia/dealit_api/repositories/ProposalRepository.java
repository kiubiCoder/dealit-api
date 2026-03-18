package com.jalia.dealit_api.repositories;

import com.jalia.dealit_api.entities.Proposal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ProposalRepository extends JpaRepository<Proposal, UUID> {
    long countByNeedId(UUID needId);

    List<Proposal> findByNeedId(UUID needId);

}
