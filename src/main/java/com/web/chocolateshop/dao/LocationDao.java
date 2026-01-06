package com.web.chocolateshop.dao;

import com.web.chocolateshop.model.Location;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LocationDao extends JpaRepository<Location, Long> {
}
