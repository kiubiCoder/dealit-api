package com.jalia.dealit_api.controllers;

import com.jalia.dealit_api.entities.Category;
import com.jalia.dealit_api.services.CategoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("ideal/api/v1/categories")
public class CategoryController {
    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @PostMapping
    ResponseEntity<Category> createCategory(@RequestBody Category category){
        category.setCreationDate(LocalDateTime.now());
        return categoryService.createCategory(category);
    }

    @GetMapping
    ResponseEntity<List<Category>> getAllCategories(){
        return categoryService.getAllCategories();
    }

    @PutMapping("{id}/update")
    ResponseEntity<String> updateCategoryState(@PathVariable UUID id){
        return categoryService.updateCategoryState(id);
    }
}
