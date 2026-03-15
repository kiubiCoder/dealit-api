package com.jalia.dealit_api.entities;

import com.jalia.dealit_api.enums.PaymentStatus;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "payments")
@Data
public class PublicationPayment {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    private Double amountPaid; // Le montant de la taxe (ex: 500 FCFA)
    private String transactionReference;
    private LocalDateTime paymentDate = LocalDateTime.now();

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", unique = true)
    private Product product;

    @Enumerated(EnumType.STRING)
    private PaymentStatus status;
}