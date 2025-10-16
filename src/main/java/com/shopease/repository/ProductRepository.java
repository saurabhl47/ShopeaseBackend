package com.shopease.repository;

import com.shopease.model.Category;
import com.shopease.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    // Top-N for home/widgets (kept)
    List<Product> findTop4ByCategoryOrderByIdDesc(Category category);

    // Legacy pageable methods (kept if used elsewhere)
    Page<Product> findByCategory(Category category, Pageable pageable);
    Page<Product> findAll(Pageable pageable);

    // Simple search without pagination (ONE declaration only)
    List<Product> findByNameContainingIgnoreCase(String name);

    // Text search with pageable (kept if used in admin screens)
    @Query("""
        SELECT p FROM Product p
        WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :q, '%'))
           OR LOWER(p.company) LIKE LOWER(CONCAT('%', :q, '%'))
           OR LOWER(p.description) LIKE LOWER(CONCAT('%', :q, '%'))
    """)
    Page<Product> search(@Param("q") String q, Pageable pageable);

    // Oracle-safe: non-paginated by-category listing used by public endpoint
    List<Product> findAllByCategoryOrderByIdDesc(Category category);

    // Public-facing reads (active only)
    List<Product> findAllByActiveTrueOrderByIdDesc();
    List<Product> findAllByCategoryAndActiveTrueOrderByIdDesc(Category category);
    List<Product> findByNameContainingIgnoreCaseAndActiveTrue(String name);

    // Optional: top-N active for widgets
    List<Product> findTop4ByCategoryAndActiveTrueOrderByIdDesc(Category category);
}
