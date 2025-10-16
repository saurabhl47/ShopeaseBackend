package com.shopease.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shopease.repository.CartItemRepository;

@Service
public class CartService {

    private final CartItemRepository cartRepo;

    public CartService(CartItemRepository cartRepo) {
        this.cartRepo = cartRepo;
    }

    @Transactional
    public void clearUserCart(Long userId) {
        // Prefer a single bulk operation to avoid per-entity remove outside tx
        cartRepo.deleteByUser_Id(userId);
    }
}
