package com.shopease.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

import com.shopease.model.User;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
 // in src/main/java/com/shopease/repository/UserRepository.java
    Optional<User> findByUsername(String username);

}
