package com.jalia.dealit_api.entities;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
public class Need {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String title; // Ex: "Recherche Mixeur Kenwood"
    private String description;
    private Double targetBudget;
    private String category; // Pour que les vendeurs puissent filtrer

    @ManyToOne
    private User requester; // Celui qui cherche

    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime expiresAt; // Un besoin est souvent temporaire

    private boolean isFulfilled = false; // Passe à true quand il a trouvé son bonheur
}
