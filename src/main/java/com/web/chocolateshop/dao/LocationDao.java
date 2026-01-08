package com.web.chocolateshop.dao;

import com.web.chocolateshop.model.Location;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LocationDao extends JpaRepository<Location, Long> {

    boolean existsByTownIgnoreCaseAndCountryIgnoreCaseAndContinentIgnoreCase(
            String town, String country, String continent
    );

    boolean existsByTownIgnoreCaseAndCountryIgnoreCaseAndContinentIgnoreCaseAndIdNot(
            String town, String country, String continent, Long id
    );
}
