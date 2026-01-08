package com.web.chocolateshop.service.impl;

import com.web.chocolateshop.dao.FactoryDao;
import com.web.chocolateshop.model.Factory;
import com.web.chocolateshop.service.FactoryService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FactoryServiceImpl implements FactoryService {

    private final FactoryDao factoryDao;

    // slova + razmak + - + '
    private static final String NAME_REGEX = "^[\\p{L}][\\p{L} \\-']*$";

    public FactoryServiceImpl(FactoryDao factoryDao) {
        this.factoryDao = factoryDao;
    }

    @Override
    public Factory findOne(Long id) {
        return factoryDao.findById(id).orElse(null);
    }

    @Override
    public List<Factory> findAll() {
        return factoryDao.findAll();
    }

    @Override
    public Factory save(Factory factory) {
        if (!isValid(factory)) return null;

        factory.setName(factory.getName().trim());

        // unique tin (CREATE)
        if (factoryDao.existsByTin(factory.getTin())) return null;

        return factoryDao.save(factory);
    }

    @Override
    public Factory update(Factory factory) {
        if (factory == null || factory.getId() == null) return null;

        Factory existing = findOne(factory.getId());
        if (existing == null) return null;

        if (!isValid(factory)) return null;

        factory.setName(factory.getName().trim());

        // unique tin (UPDATE)
        if (factoryDao.existsByTinAndIdNot(factory.getTin(), factory.getId())) return null;

        existing.setName(factory.getName());
        existing.setTin(factory.getTin());
        existing.setLocation(factory.getLocation());

        return factoryDao.save(existing);
    }

    @Override
    public void delete(Long id) {
        factoryDao.deleteById(id);
    }

    private boolean isValid(Factory factory) {
        if (factory == null) return false;

        String name = factory.getName();
        if (name == null || name.trim().isEmpty()) return false;
        if (!name.trim().matches(NAME_REGEX)) return false;

        // tin je int -> već je broj, samo granica
        if (factory.getTin() <= 0) return false;

        if (factory.getLocation() == null || factory.getLocation().getId() == null) return false;

        return true;
    }
}
