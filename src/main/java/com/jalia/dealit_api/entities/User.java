package com.jalia.dealit_api.entities;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "users")
@Data
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(unique = true, nullable = false)
    private String phoneNumber;

    @Column(unique = true)
    private String mail; // Optionnel

    private String pseudo;
    private String photoUrl; // Optionnel

    private LocalDateTime createdAt = LocalDateTime.now();
}
