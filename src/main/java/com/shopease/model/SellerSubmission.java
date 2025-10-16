package com.shopease.model;

import jakarta.persistence.*;

@Entity
@Table(name = "seller_submissions")
public class SellerSubmission {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seller_seq")
    @SequenceGenerator(name = "seller_seq", sequenceName = "SELLER_SEQ", allocationSize = 1)
    private Long id;

    @Column(nullable = false)
    private String productName;

    @Column(nullable = false)
    private String categoryName;

    @Column(nullable = false)
    private double price;

    @Column(nullable = false, length = 1000)
    private String description;

    private String company;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }
}
	