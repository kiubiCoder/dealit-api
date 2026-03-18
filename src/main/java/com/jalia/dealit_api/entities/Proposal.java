package com.jalia.dealit_api.entities;
import com.jalia.dealit_api.enums.ProposalStatus;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Data
public class Proposal {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "need_id")
    private Need need; // Le besoin auquel on répond

    @ManyToOne
    @JoinColumn(name = "seller_id")
    private User seller; // Le vendeur qui fait l'offre

    @Column(columnDefinition = "TEXT")
    private String message; // "Salut, j'ai exactement ce qu'il te faut..."

    private Double proposedPrice;
    private String productPhotoUrl; // Photo du produit réel proposé

    private LocalDateTime createdAt = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    private ProposalStatus status = ProposalStatus.PENDING;
}
