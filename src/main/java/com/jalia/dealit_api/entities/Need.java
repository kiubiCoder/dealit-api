package com.jalia.dealit_api.entities;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Data
public class Need {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    private Double minBudget;
    private Double maxBudget;
    private String city;

    @ElementCollection
    private List<String> imageUrls; // Photos de référence (ex: capture d'écran d'un modèle)

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User requester; // L'utilisateur qui a le besoin

    private LocalDateTime createdAt = LocalDateTime.now();

    private boolean isExpired = false;
    private boolean isFulfilled = false; // True quand l'acheteur a trouvé
}
