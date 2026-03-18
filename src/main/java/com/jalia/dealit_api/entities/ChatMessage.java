package com.jalia.dealit_api.entities;


import jakarta.persistence.Column;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Entity @Table
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessage {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    private String chatId; // L'ID composé (ex: "user1_user2")
    private String senderId;

    @Column(columnDefinition = "TEXT")
    private String text;

    private LocalDateTime timestamp;

    private boolean isRead = false;
}
