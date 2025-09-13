// CategoryController.java
package com.example.controller;

import com.example.model.Category;
import com.example.model.Subcategory;
import com.example.repository.CategoryRepository;
import com.example.repository.SubcategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@CrossOrigin(origins = "http://localhost:5173") // adjust for your React port
public class CategoryController {

    @Autowired
    private CategoryRepository categoryRepo;

    @Autowired
    private SubcategoryRepository subcategoryRepo;

    // Get all categories
    @GetMapping
    public List<Category> getAllCategories() {
        return categoryRepo.findAll();
    }

    // Add a category
    @PostMapping
    public Category addCategory(@RequestBody Category category) {
        return categoryRepo.save(category);
    }

    // Add subcategory to category
    @PostMapping("/{categoryId}/subcategories")
    public Subcategory addSubcategory(
            @PathVariable Long categoryId,
            @RequestBody Subcategory subcategory
    ) {
        Category category = categoryRepo.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Category not found with id " + categoryId));

        subcategory.setCategory(category);
        return subcategoryRepo.save(subcategory);
    }
}
