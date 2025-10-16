package com.shopease.service;

import com.shopease.model.Category;
import com.shopease.model.Product;
import com.shopease.repository.CategoryRepository;
import com.shopease.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository,
                          CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    public Page<Product> getAllProducts(Pageable pageable) {
        return productRepository.findAll(pageable);
    }

    public Product addProduct(Product product) {
        if (product.getName() == null || product.getName().isEmpty()) {
            throw new IllegalArgumentException("Product name is required");
        }
        if (product.getPrice() <= 0) {
            throw new IllegalArgumentException("Product price must be greater than 0");
        }
        if (product.getCategory() == null || product.getCategory().getName() == null
                || product.getCategory().getName().isBlank()) {
            throw new IllegalArgumentException("Category is required");
        }

        Category cat = categoryRepository.findByNameIgnoreCase(product.getCategory().getName())
            .orElseThrow(() -> new IllegalArgumentException("Category not found"));
        product.setCategory(cat);

        return productRepository.save(product);
    }
}
