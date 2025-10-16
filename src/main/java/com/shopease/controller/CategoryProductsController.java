package com.shopease.controller;

import com.shopease.model.Product;
import com.shopease.repository.CategoryRepository;
import com.shopease.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/category-products")
@CrossOrigin
public class CategoryProductsController {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CategoryProductsController(CategoryRepository categoryRepository,
                                      ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @GetMapping("/{name}")
    public ResponseEntity<?> listByCategory(@PathVariable String name, Pageable pageable) {
        return categoryRepository.findByNameIgnoreCase(name)
            .<ResponseEntity<Page<Product>>>map(cat ->
                ResponseEntity.ok(productRepository.findByCategory(cat, pageable))
            )
            .orElse(ResponseEntity.badRequest().body(org.springframework.data.domain.Page.empty()));
    }
}
