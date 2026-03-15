package com.jalia.dealit_api.repositories;

import com.jalia.dealit_api.entities.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;


import java.util.List;
import java.util.UUID;

public interface CategoryRepository extends JpaRepository<Category, UUID> {
    @Query("select c from Category c where c.active")
    List<Category> findAllActive();
}
