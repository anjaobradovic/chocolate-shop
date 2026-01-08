package com.web.chocolateshop.service;

import com.web.chocolateshop.model.Location;

import java.util.List;

public interface LocationService {

    List<Location> findAll();

    Location findOne(Long id);

    Location save(Location location);

    void delete(Long id);

    Location update (Location location);
}
