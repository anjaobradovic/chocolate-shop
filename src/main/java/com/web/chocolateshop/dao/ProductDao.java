package com.web.chocolateshop.dao;

import com.web.chocolateshop.model.Product;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ProductDao extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {

    // ===== Uniques (CREATE) =====
    boolean existsByNameIgnoreCase(String name);
    boolean existsByCodeIgnoreCase(String code);

    // ===== Uniques (UPDATE) =====
    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
    boolean existsByCodeIgnoreCaseAndIdNot(String code, Long id);

    // ===== Helpers (SIMILAR) =====
    Optional<Product> findFirstByNameIgnoreCase(String name);
    Optional<Product> findFirstByCodeIgnoreCase(String code);

    // ===== Active discounts =====
    @Query("""
        select p
        from Product p
        where p.discountPercent is not null
          and p.discountUntil is not null
          and p.discountUntil >= :today
        order by p.discountUntil asc
    """)
    List<Product> findActiveDiscountProducts(@Param("today") LocalDate today);

    // ===== Details page (avoid Lazy issues) =====
    @Query("""
        select p from Product p
        left join fetch p.category
        left join fetch p.factory
        where p.id = :id
    """)
    Optional<Product> findByIdWithCategoryAndFactory(@Param("id") Long id);
}