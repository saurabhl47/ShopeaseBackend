package com.shopease.controller;

import com.shopease.model.Category;
import com.shopease.model.Product;
import com.shopease.repository.CategoryRepository;
import com.shopease.repository.ProductRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@CrossOrigin
public class CategoryController {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CategoryController(CategoryRepository categoryRepository,
                              ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @GetMapping
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    // Delete category by id (needed by frontend)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!categoryRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        categoryRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // Optional: create category (used by frontend add)
    @PostMapping
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ADMIN')")
    public ResponseEntity<Category> create(@RequestBody Category req) {
        if (req.getName() == null || req.getName().isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        // prevent duplicates (case-insensitive)
        var existing = categoryRepository.findByNameIgnoreCase(req.getName().trim());
        if (existing.isPresent()) {
            return ResponseEntity.status(409).body(existing.get());
        }
        var saved = categoryRepository.save(new Category(req.getName().trim()));
        return ResponseEntity.status(201).body(saved);
    }

    // Products by category name (kept, cleaned up)
    @GetMapping("/{name}/products")
    public ResponseEntity<?> getProductsByCategory(@PathVariable String name) {
        return categoryRepository.findByNameIgnoreCase(name)
            .<ResponseEntity<List<Product>>>map(cat -> {
                List<Product> products = productRepository.findTop4ByCategoryOrderByIdDesc(cat);
                return ResponseEntity.ok(products);
            })
            .orElse(ResponseEntity.badRequest().body(List.of()));
    }
}
