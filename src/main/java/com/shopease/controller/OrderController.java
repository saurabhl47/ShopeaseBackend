package com.shopease.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.shopease.model.Order;
import com.shopease.model.Product;
import com.shopease.model.User;
import com.shopease.repository.OrderRepository;
import com.shopease.repository.ProductRepository;
import com.shopease.repository.UserRepository;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin
public class OrderController {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public OrderController(OrderRepository orderRepository, UserRepository userRepository, ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }

    @GetMapping
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    @PostMapping
    public ResponseEntity<?> createOrder(@RequestBody Order order) {
        // Validate user
        if (order.getUser() == null || order.getUser().getId() == null) {
            return ResponseEntity.badRequest().body("Order must have a valid user");
        }

        // Fetch user from DB
        User user = userRepository.findById(order.getUser().getId())
                .orElse(null);
        if (user == null) {
            return ResponseEntity.badRequest().body("User not found");
        }

        // Validate products
        if (order.getProducts() == null || order.getProducts().isEmpty()) {
            return ResponseEntity.badRequest().body("Order must have at least one product");
        }

        // Fetch products from DB and calculate total price
        double totalPrice = 0;
        for (Product p : order.getProducts()) {
            Product product = productRepository.findById(p.getId()).orElse(null);
            if (product == null) {
                return ResponseEntity.badRequest().body("Product with ID " + p.getId() + " not found");
            }
            totalPrice += product.getPrice();
        }

        order.setUser(user);
        order.setTotalPrice(totalPrice);

        Order savedOrder = orderRepository.save(order);
        return ResponseEntity.ok(savedOrder);
    }
}
