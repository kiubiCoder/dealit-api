package com.jalia.dealit_api.entities;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
public class Proposal {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "need_id")
    private Need need; // Le besoin concerné

    @ManyToOne
    @JoinColumn(name = "seller_id")
    private User seller; // Le vendeur qui propose

    private String message;
    private Double proposedPrice;
    private String productPhotoUrl; // Optionnel : photo du produit réel proposé

    private LocalDateTime createdAt = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    private ProposalStatus status = ProposalStatus.PENDING; // PENDING, ACCEPTED, REJECTED
}
