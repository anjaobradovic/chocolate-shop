package com.web.chocolateshop.dao;

import com.web.chocolateshop.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface OrderDao extends JpaRepository<Order, Long> {

    List<Order> findByCustomerIdOrderByCreatedAtDesc(Long customerId);

    @Query("""
        select distinct o
        from Order o
        left join fetch o.items i
        left join fetch i.product p
        left join fetch p.category
        left join fetch p.factory
        where o.id = :orderId
          and o.customer.id = :customerId
    """)
    Optional<Order> findByIdAndCustomerIdWithItems(
            @Param("orderId") Long orderId,
            @Param("customerId") Long customerId
    );

    @Query("""
        select distinct o
        from Order o
        left join fetch o.items i
        left join fetch i.product p
        left join fetch p.category
        left join fetch p.factory
        where o.id = :orderId
    """)
    Optional<Order> findByIdWithItems(@Param("orderId") Long orderId);

    @Query("""
        select distinct o
        from Order o
        left join fetch o.items i
        left join fetch i.product p
        where o.createdAt >= :from
          and o.createdAt < :toExclusive
    """)
    List<Order> findAllInPeriodWithItems(
            @Param("from") LocalDateTime from,
            @Param("toExclusive") LocalDateTime toExclusive
    );
}