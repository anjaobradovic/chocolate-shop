package com.web.chocolateshop.service.impl;

import com.web.chocolateshop.dao.LocationDao;
import com.web.chocolateshop.model.Location;
import com.web.chocolateshop.service.LocationService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LocationServiceImpl implements LocationService {

    private final LocationDao locationDao;

    public LocationServiceImpl(LocationDao locationDao) {
        this.locationDao = locationDao;
    }

    @Override
    public List<Location> findAll() {
        return locationDao.findAll();
    }

    @Override
    public Location findOne(Long id) {
        return locationDao.findById(id).orElse(null);
    }

    @Override
    public Location save(Location location) {
        // minimalna validacija (da ne snimi prazno)
        if (location.getTown() == null || location.getTown().trim().isEmpty()) return location;
        if (location.getCountry() == null || location.getCountry().trim().isEmpty()) return location;
        if (location.getContinent() == null || location.getContinent().trim().isEmpty()) return location;

        return locationDao.save(location);
    }

    @Override
    public void delete(Long id) {
        locationDao.deleteById(id);
    }
}
