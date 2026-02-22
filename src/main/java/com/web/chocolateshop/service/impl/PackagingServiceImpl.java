package com.web.chocolateshop.service.impl;

import com.web.chocolateshop.dao.PackagingDao;
import com.web.chocolateshop.model.Packaging;
import com.web.chocolateshop.service.PackagingService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PackagingServiceImpl implements PackagingService {

    private final PackagingDao packagingDao;

    public PackagingServiceImpl(PackagingDao packagingDao) {
        this.packagingDao = packagingDao;
    }

    @Override public List<Packaging> findAll() { return packagingDao.findAll(); }
    @Override public List<Packaging> findActive() { return packagingDao.findByActiveTrueOrderByNameAsc(); }
    @Override public Packaging findOne(Long id) { return packagingDao.findById(id).orElse(null); }

    @Override
    public Packaging create(Packaging p) {
        normalize(p);
        if (p.getName() == null || p.getName().isBlank()) throw new IllegalArgumentException("Naziv je obavezan.");
        if (packagingDao.existsByNameIgnoreCase(p.getName())) throw new IllegalArgumentException("Pakovanje već postoji.");
        return packagingDao.save(p);
    }

    @Override
    public Packaging update(Long id, Packaging p) {
        Packaging ex = findOne(id);
        if (ex == null) throw new IllegalArgumentException("Pakovanje ne postoji.");

        normalize(p);
        if (p.getName() == null || p.getName().isBlank()) throw new IllegalArgumentException("Naziv je obavezan.");
        if (packagingDao.existsByNameIgnoreCaseAndIdNot(p.getName(), id)) throw new IllegalArgumentException("Pakovanje već postoji.");

        ex.setName(p.getName());
        ex.setActive(p.isActive());
        return packagingDao.save(ex);
    }

    @Override
    public void delete(Long id) {
        packagingDao.deleteById(id);
    }

    private void normalize(Packaging p) {
        if (p == null) return;
        if (p.getName() != null) p.setName(p.getName().trim());
    }
}