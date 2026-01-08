package com.web.chocolateshop.dao;

import com.web.chocolateshop.model.Factory;
import com.web.chocolateshop.model.Location;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FactoryDao extends JpaRepository<Factory, Long> {
}
