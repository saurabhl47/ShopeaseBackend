package com.shopease.controller;

import com.shopease.dto.ProductRequest;
import com.shopease.model.Category;
import com.shopease.model.Product;
import com.shopease.model.User;
import com.shopease.repository.CategoryRepository;
import com.shopease.repository.ProductRepository;
import com.shopease.repository.UserRepository;
import com.shopease.service.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api/products")
@CrossOrigin
public class ProductController {

    private final ProductService productService;
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public ProductController(ProductService productService,
                             ProductRepository productRepository,
                             CategoryRepository categoryRepository,
                             UserRepository userRepository) {
        this.productService = productService;
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    // Public list for customer home – only active products
    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        // prefers an index-friendly query if you have many rows
        List<Product> list = productRepository.findAllByActiveTrueOrderByIdDesc();
        return ResponseEntity.ok(list);
    }

    // Public filter by category name – only active
    @GetMapping("/by-category/{name}")
    public ResponseEntity<List<Product>> byCategory(@PathVariable String name) {
        if (name == null || name.isBlank()) return ResponseEntity.ok(Collections.emptyList());
        var catOpt = categoryRepository.findByNameIgnoreCase(name.trim());
        if (catOpt.isEmpty()) return ResponseEntity.ok(Collections.emptyList());
        Category category = catOpt.get();
        return ResponseEntity.ok(productRepository.findAllByCategoryAndActiveTrueOrderByIdDesc(category));
    }

    // Public search – only active
    @GetMapping("/search")
    public ResponseEntity<List<Product>> search(@RequestParam("q") String q) {
        if (q == null || q.isBlank()) return ResponseEntity.ok(Collections.emptyList());
        return ResponseEntity.ok(productRepository.findByNameContainingIgnoreCaseAndActiveTrue(q.trim()));
    }

    // Public get by id; hides inactive from non-admins
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        var p = productRepository.findById(id).orElse(null);
        if (p == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Product not found");
        var auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        boolean isAdmin = auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()) || "ADMIN".equals(a.getAuthority()));
        if (!Boolean.TRUE.equals(p.getActive()) && !isAdmin) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Product not found");
        }
        return ResponseEntity.ok(p);
    }

    // Soft delete – admin
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ADMIN')")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        var p = productRepository.findById(id).orElse(null);
        if (p == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Product not found");
        p.setActive(false);
        productRepository.save(p);
        return ResponseEntity.noContent().build();
    }

    // Update – admin
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ADMIN')")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody ProductRequest req) {
        var existing = productRepository.findById(id).orElse(null);
        if (existing == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Product not found");

        if (req.getName() != null && !req.getName().isBlank()) existing.setName(req.getName());
        if (req.getDescription() != null) existing.setDescription(req.getDescription());
        if (req.getCompany() != null && !req.getCompany().isBlank()) existing.setCompany(req.getCompany());
        if (req.getPrice() != null) {
            if (req.getPrice() <= 0) return ResponseEntity.badRequest().body("Valid price is required");
            existing.setPrice(req.getPrice());
        }
        if (req.getStock() != null) {
            if (req.getStock() < 0) return ResponseEntity.badRequest().body("Valid stock is required");
            existing.setStock(req.getStock());
        }
        if (req.getCategoryId() != null) {
            Category cat = categoryRepository.findById(req.getCategoryId()).orElse(null);
            if (cat == null) return ResponseEntity.badRequest().body("Category not found");
            existing.setCategory(cat);
        }
        if (req.getActive() != null) existing.setActive(req.getActive());

        return ResponseEntity.ok(productRepository.save(existing));
    }

    // Create – vendor/admin
    @PostMapping
    @PreAuthorize("hasAnyAuthority('ROLE_VENDOR','ROLE_ADMIN','ADMIN')")
    public ResponseEntity<?> create(@jakarta.validation.Valid @RequestBody ProductRequest req, Authentication auth) {
        if (req.getCategoryId() == null) return ResponseEntity.badRequest().body("Category is required");
        Category category = categoryRepository.findById(req.getCategoryId()).orElse(null);
        if (category == null) return ResponseEntity.badRequest().body("Category not found");
        if (req.getName() == null || req.getName().isBlank()) return ResponseEntity.badRequest().body("Name is required");
        if (req.getPrice() == null || req.getPrice() <= 0) return ResponseEntity.badRequest().body("Valid price is required");
        if (req.getStock() == null || req.getStock() < 0) return ResponseEntity.badRequest().body("Valid stock is required");

        String email = auth != null ? auth.getName() : null;
        if (email == null || email.isBlank()) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unauthenticated");
        User vendor = userRepository.findByEmail(email).orElse(null);
        if (vendor == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Vendor not found");

        Product p = new Product();
        p.setName(req.getName());
        p.setDescription(req.getDescription());
        p.setPrice(req.getPrice());
        p.setStock(req.getStock());
        p.setCategory(category);
        if (req.getCompany() != null && !req.getCompany().isBlank()) p.setCompany(req.getCompany());
        p.setActive(true);
        p.setVendor(vendor);

        return ResponseEntity.status(HttpStatus.CREATED).body(productRepository.save(p));
    }
}
