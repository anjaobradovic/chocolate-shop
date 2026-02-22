package com.web.chocolateshop.service.impl;

import com.web.chocolateshop.dao.AddonDao;
import com.web.chocolateshop.model.Addon;
import com.web.chocolateshop.service.AddonService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AddonServiceImpl implements AddonService {

    private final AddonDao addonDao;

    public AddonServiceImpl(AddonDao addonDao) {
        this.addonDao = addonDao;
    }

    @Override public List<Addon> findAll() { return addonDao.findAll(); }
    @Override public List<Addon> findActive() { return addonDao.findByActiveTrueOrderByNameAsc(); }
    @Override public Addon findOne(Long id) { return addonDao.findById(id).orElse(null); }

    @Override
    public Addon create(Addon a) {
        normalize(a);
        if (a.getName() == null || a.getName().isBlank()) throw new IllegalArgumentException("Naziv je obavezan.");
        if (addonDao.existsByNameIgnoreCase(a.getName())) throw new IllegalArgumentException("Dodatak već postoji.");
        return addonDao.save(a);
    }

    @Override
    public Addon update(Long id, Addon a) {
        Addon ex = findOne(id);
        if (ex == null) throw new IllegalArgumentException("Dodatak ne postoji.");

        normalize(a);
        if (a.getName() == null || a.getName().isBlank()) throw new IllegalArgumentException("Naziv je obavezan.");
        if (addonDao.existsByNameIgnoreCaseAndIdNot(a.getName(), id)) throw new IllegalArgumentException("Dodatak već postoji.");

        ex.setName(a.getName());
        ex.setPrice(a.getPrice());
        ex.setActive(a.isActive());
        return addonDao.save(ex);
    }

    @Override
    public void delete(Long id) {
        addonDao.deleteById(id);
    }

    private void normalize(Addon a) {
        if (a == null) return;
        if (a.getName() != null) a.setName(a.getName().trim());
        if (a.getPrice() == null) a.setPrice(null);
    }
}