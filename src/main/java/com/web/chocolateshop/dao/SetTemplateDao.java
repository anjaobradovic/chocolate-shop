package com.web.chocolateshop.dao;

import com.web.chocolateshop.model.SetTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SetTemplateDao extends JpaRepository<SetTemplate, Long> {
    List<SetTemplate> findByActiveTrueOrderByRowsAscColsAsc();
    boolean existsByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
}