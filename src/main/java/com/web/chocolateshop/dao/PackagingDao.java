package com.web.chocolateshop.dao;

import com.web.chocolateshop.model.Packaging;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PackagingDao extends JpaRepository<Packaging, Long> {
    Optional<Packaging> findByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    List<Packaging> findByActiveTrueOrderByNameAsc();
}