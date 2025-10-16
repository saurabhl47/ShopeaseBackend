package com.shopease.controller;

import java.util.List;

import com.shopease.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.shopease.dto.OrderResponse;
import com.shopease.dto.PlaceOrderRequest;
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

    private final OrderService orderService;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public OrderController(OrderRepository orderRepository,
                           UserRepository userRepository,
                           ProductRepository productRepository,
                           OrderService orderService) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.orderService = orderService;
    }

    @GetMapping("/my")
    @PreAuthorize("hasAuthority('ROLE_CUSTOMER')")
    public ResponseEntity<?> myOrders(Authentication auth) {
        String email = (auth != null) ? auth.getName() : null;
        if (email == null || email.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unauthenticated");
        }
        return userRepository.findByEmail(email)
            .<ResponseEntity<?>>map(user -> {
                List<Order> allWithProducts = orderRepository.findAllByUserWithProductsOrderByIdDesc(user);
                List<Order> top5 = allWithProducts.size() > 5 ? allWithProducts.subList(0, 5) : allWithProducts;
                List<OrderResponse> respList = top5.stream().map(this::toDto).toList();
                return ResponseEntity.ok(respList);
            })
            .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found for email: " + email));
    }

    @GetMapping("/recent/{userId}")
    public ResponseEntity<?> recentOrders(@PathVariable Long userId) {
        return userRepository.findById(userId)
            .<ResponseEntity<?>>map(u -> {
                List<Order> allWithProducts = orderRepository.findAllByUserWithProductsOrderByIdDesc(u);
                List<Order> top5 = allWithProducts.size() > 5 ? allWithProducts.subList(0, 5) : allWithProducts;
                List<OrderResponse> resp = top5.stream().map(this::toDto).toList();
                return ResponseEntity.ok(resp);
            })
            .orElse(ResponseEntity.badRequest().body(java.util.Collections.<OrderResponse>emptyList()));
    }

    @GetMapping("/vendor")
    @PreAuthorize("hasAuthority('ROLE_VENDOR') or hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<?> vendorOrders(Authentication auth) {
        String email = (auth != null) ? auth.getName() : null;
        if (email == null || email.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unauthenticated");
        }
        User vendor = userRepository.findByEmail(email).orElse(null);
        if (vendor == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Vendor not found for email: " + email);
        }
        List<Order> orders = orderRepository.findAllForVendorWithProducts(vendor.getId());
        List<OrderResponse> resp = orders.stream().map(this::toDto).toList();
        return ResponseEntity.ok(resp);
    }

    public static record CreateOrderReq(Long productId, Integer quantity) {}

    @PostMapping("/place")
    @PreAuthorize("hasAuthority('ROLE_CUSTOMER')")
    public ResponseEntity<?> placeOrder(@RequestBody PlaceOrderRequest req, Authentication auth) {
        if (req == null || req.getProductId() == null || req.getQuantity() == null || req.getQuantity() <= 0) {
            return ResponseEntity.badRequest().body("productId and positive quantity required");
        }
        if (req.getCustomerName() == null || req.getCustomerName().isBlank()) {
            return ResponseEntity.badRequest().body("Customer name is required");
        }
        if (req.getMobile() == null || req.getMobile().isBlank()) {
            return ResponseEntity.badRequest().body("Mobile is required");
        }
        if (req.getAddress() == null || req.getAddress().isBlank()) {
            return ResponseEntity.badRequest().body("Address is required");
        }
        if (req.getPaymentMethod() == null) {
            return ResponseEntity.badRequest().body("Payment method is required");
        }

        String email = auth != null ? auth.getName() : null;
        if (email == null || email.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unauthenticated");
        }
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found for email: " + email);
        }

        Product product = productRepository.findById(req.getProductId()).orElse(null);
        if (product == null) {
            return ResponseEntity.badRequest().body("Product not found");
        }

        // Stock validation and deduction
        Integer currentStock = product.getStock() == null ? 0 : product.getStock();
        if (currentStock < req.getQuantity()) {
            return ResponseEntity.badRequest().body("Insufficient stock");
        }
        product.setStock(currentStock - req.getQuantity());
        productRepository.save(product);

        Order order = new Order();
        order.setUser(user);
        order.setCustomerName(req.getCustomerName());
        order.setMobile(req.getMobile());
        order.setAddress(req.getAddress());
        order.setPaymentMethod(req.getPaymentMethod());
        order.setStatus("PLACED");
        order.setProducts(java.util.List.of(product));

        Double unitPriceObj = product.getPrice();
        double unitPrice = unitPriceObj != null ? unitPriceObj.doubleValue() : 0.0d;
        int qty = req.getQuantity();
        double total = unitPrice * qty;
        order.setTotalPrice(total);


        Order saved = orderRepository.save(order);
        Order withProducts = orderRepository.findByIdWithProducts(saved.getId()).orElse(saved);

        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(withProducts));
    }

    @PutMapping("/{orderId}/status/{status}")
    @PreAuthorize("hasAuthority('ROLE_VENDOR') or hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<?> updateOrderStatus(@PathVariable Long orderId, @PathVariable String status) {
        try {
            boolean validStatus = java.util.Arrays.asList(
                "PLACED", "ACCEPTED", "REJECTED", "SHIPPED", "OUT FOR DELIVERY", "DELIVERED"
            ).contains(status.toUpperCase());
            if (!validStatus) {
                return ResponseEntity.badRequest().body("Invalid status value.");
            }
            boolean updated = orderService.updateOrderStatus(orderId, status.toUpperCase());
            if (!updated) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Order not found or couldn't update");
            }
            return ResponseEntity.ok("Order status updated to " + status);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error: " + e.getMessage());
        }
    }

    private OrderResponse toDto(Order o) {
        OrderResponse dto = new OrderResponse();
        dto.id = o.getId();
        dto.customerName = o.getCustomerName();
        dto.mobile = o.getMobile();
        dto.address = o.getAddress();
        dto.paymentMethod = o.getPaymentMethod();
        dto.status = o.getStatus();
        dto.totalPrice = o.getTotalPrice();
        dto.userId = o.getUser() != null ? o.getUser().getId() : null;

        dto.products = o.getProducts().stream().map(prod -> {
            OrderResponse.ProductItem pi = new OrderResponse.ProductItem();
            pi.id = prod.getId();
            pi.name = prod.getName();
            pi.price = prod.getPrice();
            pi.stock = prod.getStock();
            pi.quantity = 1; // TEMP until OrderItem is introduced

            if (prod.getCategory() != null) {
                OrderResponse.CategoryItem ci = new OrderResponse.CategoryItem();
                ci.id = prod.getCategory().getId();
                ci.name = prod.getCategory().getName();
                pi.category = ci;
            }
            return pi;
        }).toList();

        return dto;
    }
}
