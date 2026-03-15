package com.jalia.dealit_api.services;

import com.jalia.dealit_api.entities.Category;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.UUID;

public interface CategoryService {

    ResponseEntity<Category> createCategory(Category category);
    ResponseEntity<List<Category>> getAllCategories();

    ResponseEntity<String> updateCategoryState(UUID id);
}
