package com.jalia.dealit_api.dto;

import com.jalia.dealit_api.entities.Need;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class NeedSummaryDTO {
    private String id;
    private String title;
    private String description;
    private Double maxBudget;
    private LocalDateTime createdAt;
    private long proposalCount; // Le fameux compteur
    private boolean isFulfilled;

    // Constructeur pratique pour convertir l'entité Need + le compte
    public NeedSummaryDTO(Need need, long proposalCount) {
        this.id = String.valueOf(need.getId());
        this.title = need.getTitle();
        this.description = need.getDescription();
        this.maxBudget = need.getMaxBudget();
        this.createdAt = need.getCreatedAt();
        this.proposalCount = proposalCount;
        this.isFulfilled = need.isFulfilled();
    }
}
