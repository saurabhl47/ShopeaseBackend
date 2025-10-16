package com.shopease.model;

import jakarta.persistence.*;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "product_seq")
    @SequenceGenerator(name = "product_seq", sequenceName = "PRODUCT_SEQ", allocationSize = 1)
    private Long id;

    @Column(nullable = false)
    private String name;

    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    // Product owner (vendor)
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "vendor_id")
    private User vendor;

    // can keep nullable=false if you always set it
    private Boolean active = true;

    @Column(nullable = false)
    private double price;

    @Column(nullable = false)
    private Integer stock = 0;

    private String description;
    private String company;

    public Product() {}

    public Product(String name, Category category, double price, String description, String company, Integer stock) {
        this.name = name;
        this.category = category;
        this.price = price;
        this.description = description;
        this.company = company;
        this.stock = stock;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }

    public User getVendor() { return vendor; }
    public void setVendor(User vendor) { this.vendor = vendor; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = (stock == null || stock < 0) ? 0 : stock; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }
}
