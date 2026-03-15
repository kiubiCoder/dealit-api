package com.jalia.dealit_api.implementations;

import com.jalia.dealit_api.entities.Category;
import com.jalia.dealit_api.repositories.CategoryRepository;
import com.jalia.dealit_api.services.CategoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryServiceImpl(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    public ResponseEntity<Category> createCategory(Category category) {
        Category savedCategory = categoryRepository.save(category);
        return ResponseEntity.ok().body(savedCategory);
    }

    @Override
    public ResponseEntity<List<Category>> getAllCategories() {
        List<Category> categories = categoryRepository.findAllActive();
        return ResponseEntity.ok().body(categories);
    }

    @Override
    public ResponseEntity<String> updateCategoryState(UUID id) {
        Category categoryToUpdate = categoryRepository.findById(id).orElseThrow();
        boolean status = categoryToUpdate.isActive();
        categoryToUpdate.setActive(!status);
        return ResponseEntity.ok().body("Catégorie " + (status?"désactivée":"activée"));
    }
}
