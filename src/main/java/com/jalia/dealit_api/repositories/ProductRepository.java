package com.jalia.dealit_api.repositories;

import com.jalia.dealit_api.entities.Product;
import com.jalia.dealit_api.enums.ProductStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, UUID> {

    // Recherche globale avec filtres
    @Query("SELECT p FROM Product p LEFT JOIN FETCH p.category LEFT JOIN FETCH p.seller " +
            "WHERE p.status = :status " +
            "AND (:q IS NULL OR :q = '' OR p.title ILIKE CONCAT('%', :q, '%') OR p.description ILIKE CONCAT('%', :q, '%')) " +
            "AND (:min IS NULL OR p.price >= :min) " +
            "AND (:max IS NULL OR p.price <= :max)")
    Page<Product> findByStatusAndSearch(
            @Param("status") ProductStatus status,
            @Param("q") String q,
            @Param("min") Double min,
            @Param("max") Double max,
            Pageable pageable);

    // Recherche par catégorie avec filtres
    @Query("SELECT p FROM Product p LEFT JOIN FETCH p.category LEFT JOIN FETCH p.seller " +
            "WHERE p.status = :status AND p.category.id = :categoryId " +
            "AND (:q IS NULL OR :q = '' OR p.title ILIKE %:q% OR p.description ILIKE %:q%) " +
            "AND (:min IS NULL OR p.price >= :min) " +
            "AND (:max IS NULL OR p.price <= :max)")
    Page<Product> findByStatusAndCategoryIdAndSearch(
            @Param("status") ProductStatus status,
            @Param("categoryId") UUID categoryId,
            @Param("q") String q,
            @Param("min") Double min,
            @Param("max") Double max,
            Pageable pageable
    );

    @Query("SELECT p FROM Product p LEFT JOIN FETCH p.category LEFT JOIN FETCH p.seller WHERE p.seller.id = :userId")
    Page<Product> getUserProducts(@Param("userId") UUID userId, Pageable pageable);
}