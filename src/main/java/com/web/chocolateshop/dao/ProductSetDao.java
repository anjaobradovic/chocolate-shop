package com.web.chocolateshop.dao;

import com.web.chocolateshop.model.ProductSet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.Optional;

public interface ProductSetDao extends JpaRepository<ProductSet, Long> {

    @Query("""
      select ps from ProductSet ps
      left join fetch ps.template t
      left join fetch ps.slots s
      left join fetch s.product p
      where ps.id = :id
    """)
    Optional<ProductSet> findByIdFull(Long id);
}