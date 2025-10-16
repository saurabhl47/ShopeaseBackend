package com.shopease.dto;

import java.util.List;

import com.shopease.model.PaymentMethod;

public class OrderResponse {
    public Long id;
    public String customerName;
    public String mobile;
    public String address;
    public PaymentMethod paymentMethod;
    public String status;
    public Double totalPrice;
    public Long userId;
    public List<ProductItem> products;

    public static class ProductItem {
        public Long id;
        public String name;
        public Double price;
        public Integer stock;
        public CategoryItem category;
        public Integer quantity; // NEW
    }

    public static class CategoryItem {
        public Long id;
        public String name;
    }
}
