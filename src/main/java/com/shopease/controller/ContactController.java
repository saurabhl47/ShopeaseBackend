package com.shopease.controller;

import com.shopease.model.ContactMessage;
import com.shopease.repository.ContactMessageRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/contact")
@CrossOrigin
public class ContactController {

    private final ContactMessageRepository repo;

    public ContactController(ContactMessageRepository repo) {
        this.repo = repo;
    }

    @PostMapping
    public ResponseEntity<?> submit(@RequestBody ContactMessage c) {
        if (c.getName() == null || c.getName().isBlank()) {
            return ResponseEntity.badRequest().body("Name is required");
        }
        if (c.getEmail() == null || c.getEmail().isBlank()) {
            return ResponseEntity.badRequest().body("Email is required");
        }
        if (c.getPhone() == null || !c.getPhone().matches("\\d{10}")) {
            return ResponseEntity.badRequest().body("Valid 10-digit phone is required");
        }
        if (c.getMessage() == null || c.getMessage().isBlank()) {
            return ResponseEntity.badRequest().body("Message is required");
        }
        return ResponseEntity.ok(repo.save(c));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getOne(@PathVariable Long id) {
        return repo.findById(id)
            .<ResponseEntity<ContactMessage>>map(ResponseEntity::ok)
            .orElse(ResponseEntity.badRequest().body((ContactMessage) null));
    }
}
