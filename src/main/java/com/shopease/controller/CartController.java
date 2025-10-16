package com.shopease.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.shopease.model.CartItem;
import com.shopease.model.Product;
import com.shopease.model.User;
import com.shopease.repository.CartItemRepository;
import com.shopease.repository.ProductRepository;
import com.shopease.repository.UserRepository;
import com.shopease.service.CartService;

@RestController
@RequestMapping("/api/cart")
@CrossOrigin
public class CartController {

    private final CartItemRepository cartRepo;
    private final UserRepository userRepo;
    private final ProductRepository productRepo;
    private final CartService cartService;

    public CartController(CartItemRepository cartRepo, UserRepository userRepo, ProductRepository productRepo, CartService cartService) {
        this.cartRepo = cartRepo;
        this.userRepo = userRepo;
        this.productRepo = productRepo;
        this.cartService = cartService;
    }

    private User currentUser(Authentication auth) {
        if (auth == null) return null;
        String principal = auth.getName();
        if (principal == null || principal.isBlank()) return null;
        return userRepo.findByEmail(principal).orElseGet(() -> userRepo.findByUsername(principal).orElse(null));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_CUSTOMER')")
    public ResponseEntity<?> addToCart(@RequestBody Map<String, Object> body, Authentication auth) {
        User user = currentUser(auth);
        if (user == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unauthenticated");

        Long productId = body.get("productId") instanceof Number ? ((Number) body.get("productId")).longValue() : null;
        Integer qtyReq = body.get("quantity") instanceof Number ? ((Number) body.get("quantity")).intValue() : 1;
        if (productId == null || qtyReq == null || qtyReq <= 0) {
            return ResponseEntity.badRequest().body("productId and positive quantity required");
        }

        Product product = productRepo.findById(productId).orElse(null);
        if (product == null) return ResponseEntity.badRequest().body("Product not found");

        CartItem item = cartRepo.findByUserIdAndProductId(user.getId(), productId).orElse(null);
        if (item == null) {
            item = new CartItem();
            item.setUser(user);
            item.setProduct(product);
            item.setQuantity(qtyReq);
            item.setPriceAtAdd(java.math.BigDecimal.valueOf(product.getPrice()));
        } else {
            item.setQuantity(item.getQuantity() + qtyReq);
        }
        CartItem saved = cartRepo.save(item);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(saved));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('ROLE_CUSTOMER')")
    public ResponseEntity<?> myCart(Authentication auth) {
        User user = currentUser(auth);
        if (user == null) return ResponseEntity.status(401).body("Unauthenticated");
        var items = cartRepo.findAllByUserIdWithProduct(user.getId());
        return ResponseEntity.ok(items.stream().map(this::toDto).toList());
    }

    @PutMapping("/{itemId}")
    @PreAuthorize("hasAuthority('ROLE_CUSTOMER')")
    public ResponseEntity<?> updateQuantity(@PathVariable Long itemId, @RequestBody Map<String, Object> body, Authentication auth) {
        User user = currentUser(auth);
        if (user == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unauthenticated");
        Integer qty = body.get("quantity") instanceof Number ? ((Number) body.get("quantity")).intValue() : null;
        if (qty == null || qty <= 0) return ResponseEntity.badRequest().body("Positive quantity required");

        CartItem item = cartRepo.findById(itemId).orElse(null);
        if (item == null || !item.getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Cart item not found");
        }
        item.setQuantity(qty);
        return ResponseEntity.ok(toDto(cartRepo.save(item)));
    }

    @DeleteMapping("/{itemId}")
    @PreAuthorize("hasAuthority('ROLE_CUSTOMER')")
    public ResponseEntity<?> removeItem(@PathVariable Long itemId, Authentication auth) {
        User user = currentUser(auth);
        if (user == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unauthenticated");
        CartItem item = cartRepo.findById(itemId).orElse(null);
        if (item == null || !item.getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Cart item not found");
        }
        cartRepo.delete(item);
        return ResponseEntity.ok("Removed");
    }

    // Clear all items (DELETE /api/cart)
    @DeleteMapping
    @PreAuthorize("hasAnyAuthority('ROLE_CUSTOMER','CUSTOMER')")
    public ResponseEntity<?> clear(Authentication auth) {
        User user = currentUser(auth);
        if (user == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unauthenticated");
        cartService.clearUserCart(user.getId()); // transactional bulk delete
        return ResponseEntity.ok("Cleared");
    }

    private record CartItemDto(Long id, Long productId, String name, Double price, Integer stock, Integer quantity, String category) {}

    private CartItemDto toDto(CartItem c) {
        Product p = c.getProduct();
        return new CartItemDto(
            c.getId(),
            p != null ? p.getId() : null,
            p != null ? p.getName() : null,
            p != null ? p.getPrice() : null,
            p != null ? p.getStock() : null,
            c.getQuantity(),
            (p != null && p.getCategory() != null) ? p.getCategory().getName() : null
        );
    }
}
