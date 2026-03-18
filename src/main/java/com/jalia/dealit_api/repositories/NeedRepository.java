package com.jalia.dealit_api.repositories;

import com.jalia.dealit_api.entities.Need;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface NeedRepository extends JpaRepository<Need, UUID> {
    // Récupérer les besoins actifs par ordre de création
    List<Need> findAllByIsExpiredFalseAndIsFulfilledFalseOrderByCreatedAtDesc();

    // Récupérer les besoins d'un utilisateur spécifique
    List<Need> findByRequesterId(UUID userId);

}
