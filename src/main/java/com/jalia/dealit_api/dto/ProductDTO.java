package com.jalia.dealit_api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.UUID;

@Data
@AllArgsConstructor
public class ProductDTO {
    private UUID id;
    private String title;
    private Double price;
    private String categoryName;
    private String sellerName;
    private String firstImageUrl; // On ne prend que la première image pour la miniature
}
