package com.shopease.controller;

import com.shopease.model.SellerSubmission;
import com.shopease.repository.SellerSubmissionRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sell")
@CrossOrigin
public class SellerSubmissionController {

    private final SellerSubmissionRepository repo;

    public SellerSubmissionController(SellerSubmissionRepository repo) {
        this.repo = repo;
    }

    @PostMapping
    public ResponseEntity<?> submit(@RequestBody SellerSubmission s) {
        if (s.getProductName() == null || s.getProductName().isBlank()) {
            return ResponseEntity.badRequest().body("Product name is required");
        }
        if (s.getCategoryName() == null || s.getCategoryName().isBlank()) {
            return ResponseEntity.badRequest().body("Category is required");
        }
        if (s.getPrice() <= 0) {
            return ResponseEntity.badRequest().body("Price must be greater than 0");
        }
        if (s.getDescription() == null || s.getDescription().isBlank()) {
            return ResponseEntity.badRequest().body("Description is required");
        }
        return ResponseEntity.ok(repo.save(s));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getOne(@PathVariable Long id) {
        return repo.findById(id)
            .<ResponseEntity<SellerSubmission>>map(ResponseEntity::ok)
            .orElse(ResponseEntity.badRequest().body((SellerSubmission) null));
    }
}
