package com.web.chocolateshop.dao;

import com.web.chocolateshop.model.Addon;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AddonDao extends JpaRepository<Addon, Long> {
    Optional<Addon> findByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    List<Addon> findByActiveTrueOrderByNameAsc();
}