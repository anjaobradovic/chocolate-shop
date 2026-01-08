package com.web.chocolateshop.service.impl;

import com.web.chocolateshop.dao.FactoryDao;
import com.web.chocolateshop.model.Factory;
import com.web.chocolateshop.service.FactoryService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FactoryServiceImpl implements FactoryService {

    private final FactoryDao factoryDao;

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
        // minimalna validacija (ne snimaj prazno)
        if (factory == null) return null;
        if (factory.getName() == null || factory.getName().trim().isEmpty()) return null;
        // TIN je int kod tebe, pa samo provjeri da li je "normalan"
        if (factory.getTin() <= 0) return null;

        // image može biti null (po tvom modelu)
        // location zavisi kako si zamislila: ja bih tražio da nije null
        if (factory.getLocation() == null) return null;

        factory.setName(factory.getName().trim());
        if (factory.getImage() != null) factory.setImage(factory.getImage().trim());

        return factoryDao.save(factory);
    }

    @Override
    public Factory update(Factory factory) {
        if (factory == null || factory.getId() == null) return null;

        Factory existing = findOne(factory.getId());
        if (existing == null) return null;

        if (factory.getName() == null || factory.getName().trim().isEmpty()) return null;
        if (factory.getTin() <= 0) return null;
        if (factory.getLocation() == null) return null;

        existing.setName(factory.getName().trim());
        existing.setTin(factory.getTin());
        existing.setImage(factory.getImage() == null ? null : factory.getImage().trim());
        existing.setLocation(factory.getLocation());

        return factoryDao.save(existing);
    }

    @Override
    public void delete(Long id) {
        factoryDao.deleteById(id);
    }
}
