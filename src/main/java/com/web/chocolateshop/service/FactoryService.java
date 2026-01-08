package com.web.chocolateshop.service;

import com.web.chocolateshop.model.Factory;
import com.web.chocolateshop.model.Location;

import java.util.List;

public interface FactoryService {
    List<Factory> findAll();

    Factory findOne(Long id);

    void delete(Long id);

    Factory save (Factory  factory);

    Factory update (Factory factory);


}
