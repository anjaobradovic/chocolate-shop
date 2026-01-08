package com.web.chocolateshop.dao;

import com.web.chocolateshop.model.Factory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FactoryDao extends JpaRepository<Factory, Long> {
    boolean existsByTin(int tin);
    boolean existsByTinAndIdNot(int tin, Long id);
}
