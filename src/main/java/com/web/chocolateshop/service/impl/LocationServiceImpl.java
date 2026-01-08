package com.web.chocolateshop.service.impl;

import com.web.chocolateshop.dao.LocationDao;
import com.web.chocolateshop.model.Location;
import com.web.chocolateshop.service.LocationService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LocationServiceImpl implements LocationService {

    private final LocationDao locationDao;

    // dozvoli slova (uključujući č/ć/š/đ/ž), razmak i crtica
    private static final String TEXT_REGEX = "^[\\p{L}][\\p{L} \\-']*$";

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
        if (!isValid(location)) return null;

        normalize(location);

        // DUPLIKAT (CREATE)
        boolean exists = locationDao.existsByTownIgnoreCaseAndCountryIgnoreCaseAndContinentIgnoreCase(
                location.getTown(), location.getCountry(), location.getContinent()
        );
        if (exists) return null;

        return locationDao.save(location);
    }

    @Override
    public Location update(Location location) {
        if (location == null || location.getId() == null) return null;

        Location existing = findOne(location.getId());
        if (existing == null) return null;

        if (!isValid(location)) return null;

        normalize(location);

        // DUPLIKAT (UPDATE) - sve isto, ali nije dozvoljeno da postoji drugi zapis sa istom kombinacijom
        boolean existsOther = locationDao.existsByTownIgnoreCaseAndCountryIgnoreCaseAndContinentIgnoreCaseAndIdNot(
                location.getTown(), location.getCountry(), location.getContinent(), location.getId()
        );
        if (existsOther) return null;

        existing.setTown(location.getTown());
        existing.setCountry(location.getCountry());
        existing.setContinent(location.getContinent());

        return locationDao.save(existing);
    }

    @Override
    public void delete(Long id) {
        locationDao.deleteById(id);
    }

    private boolean isValid(Location location) {
        if (location == null) return false;

        String town = location.getTown();
        String country = location.getCountry();
        String continent = location.getContinent();

        if (town == null || town.trim().isEmpty()) return false;
        if (country == null || country.trim().isEmpty()) return false;
        if (continent == null || continent.trim().isEmpty()) return false;

        town = town.trim();
        country = country.trim();
        continent = continent.trim();

        // spriječi 010101, brojeve, specijalne
        if (!town.matches(TEXT_REGEX)) return false;
        if (!country.matches(TEXT_REGEX)) return false;
        if (!continent.matches(TEXT_REGEX)) return false;

        return true;
    }

    private void normalize(Location location) {
        location.setTown(location.getTown().trim());
        location.setCountry(location.getCountry().trim());
        location.setContinent(location.getContinent().trim());
    }
}
