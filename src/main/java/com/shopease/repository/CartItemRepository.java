package com.shopease.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.shopease.model.CartItem;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    // find a single cart row for a user + product
    @Query("select c from CartItem c where c.user.id = :userId and c.product.id = :productId")
    Optional<CartItem> findByUserIdAndProductId(@Param("userId") Long userId, @Param("productId") Long productId);

    // list all cart rows for a user (fetch join product to avoid N+1)
    @Query("""
           select c from CartItem c
           join fetch c.product p
           where c.user.id = :userId
           order by c.createdAt desc, c.id desc
           """)
    List<CartItem> findAllByUserIdWithProduct(@Param("userId") Long userId);

    // simple list without fetch join (optional)
    List<CartItem> findAllByUser_IdOrderByCreatedAtDesc(Long userId);

    // bulk delete user cart
    Long deleteByUser_Id(Long userId);
}
