package com.shopease.controller;

import com.shopease.model.User;
import com.shopease.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/account")
@CrossOrigin
public class AccountController {

    private final UserRepository userRepository;

    public AccountController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/{userId}")
    public ResponseEntity<?> getProfile(@PathVariable Long userId) {
        return userRepository.findById(userId)
            .<ResponseEntity<User>>map(ResponseEntity::ok)
            .orElse(ResponseEntity.badRequest().body((User) null));
    }

    @PutMapping("/{userId}")
    public ResponseEntity<?> updateProfile(@PathVariable Long userId, @RequestBody User updated) {
        return userRepository.findById(userId)
            .<ResponseEntity<User>>map(u -> {
                if (updated.getName() != null) u.setName(updated.getName());
                if (updated.getPhone() != null) u.setPhone(updated.getPhone());
                if (updated.getAddress() != null) u.setAddress(updated.getAddress());
                return ResponseEntity.ok(userRepository.save(u));
            })
            .orElse(ResponseEntity.badRequest().body((User) null));
    }
}
