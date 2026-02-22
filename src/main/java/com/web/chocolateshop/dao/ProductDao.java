package com.web.chocolateshop.dao;

import com.web.chocolateshop.model.Product;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ProductDao extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {

    boolean existsByNameIgnoreCase(String name);
    boolean existsByCodeIgnoreCase(String code);
    Optional<Product> findFirstByNameIgnoreCase(String name);
    Optional<Product> findFirstByCodeIgnoreCase(String code);

    @Query("""
        select p
        from Product p
        where p.discountPercent is not null
          and p.discountUntil is not null
          and p.discountUntil >= :today
        order by p.discountUntil asc
    """)
    List<Product> findActiveDiscountProducts(@Param("today") LocalDate today);

    @Query("""
        select p from Product p
        left join fetch p.category
        left join fetch p.factory
        where p.id = :id
    """)
    Optional<Product> findByIdWithCategoryAndFactory(@Param("id") Long id);
}