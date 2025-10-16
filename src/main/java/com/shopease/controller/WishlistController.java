package com.shopease.controller;

import com.shopease.exception.ResourceNotFoundException;
import com.shopease.model.Product;
import com.shopease.model.User;
import com.shopease.model.Wishlist;
import com.shopease.repository.ProductRepository;
import com.shopease.repository.UserRepository;
import com.shopease.repository.WishlistRepository;
import com.shopease.service.WishlistService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/wishlist")
@CrossOrigin(origins = "*")
public class WishlistController {

    private final WishlistRepository wishlistRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final WishlistService wishlistService;

    public WishlistController(WishlistRepository wishlistRepository,
                              UserRepository userRepository,
                              ProductRepository productRepository,
                              WishlistService wishlistService) {
        this.wishlistRepository = wishlistRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.wishlistService = wishlistService;
    }

    private User currentUser(Authentication auth) {
        String email = auth.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    @GetMapping
    public List<Wishlist> list(Authentication auth) {
        return wishlistRepository.findAllByUserId(currentUser(auth).getId());
    }


    public static record AddReq(Long productId) {}

    @PostMapping
    public ResponseEntity<?> add(@RequestBody AddReq req, Authentication auth) {
        if (req == null || req.productId() == null) {
            return ResponseEntity.badRequest().body("productId is required");
        }
        User user = currentUser(auth);
        Product product = productRepository.findById(req.productId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        if (wishlistRepository.countByUserIdAndProductId(user.getId(), product.getId()) > 0) {
            return ResponseEntity.status(409).body("Already in wishlist");
        }

        Wishlist saved = wishlistRepository.save(new Wishlist(user, product));
        return ResponseEntity.created(URI.create("/api/wishlist/" + saved.getId())).body(saved);
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<?> remove(@PathVariable Long productId, Authentication auth) {
        wishlistService.removeForUserAndProduct(auth.getName(), productId);
        return ResponseEntity.noContent().build();
    }

}
