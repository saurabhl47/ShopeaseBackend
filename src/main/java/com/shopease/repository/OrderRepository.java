package com.shopease.repository;

import com.shopease.model.Order;
import com.shopease.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    @Query("""
       select distinct o from Order o
       left join fetch o.products p
       where o.user = :user
       order by o.id desc
    """)
    List<Order> findAllByUserWithProductsOrderByIdDesc(@Param("user") User user);

    @Query("""
       select distinct o from Order o
       left join fetch o.products p
       left join p.category c
       where o.id = :id
    """)
    Optional<Order> findByIdWithProducts(@Param("id") Long id);

    @Query("""
       select distinct o from Order o
       join o.products p
       where p.vendor.id = :vendorId
       order by o.id desc
    """)
    List<Order> findAllForVendorWithProducts(@Param("vendorId") Long vendorId);
}
