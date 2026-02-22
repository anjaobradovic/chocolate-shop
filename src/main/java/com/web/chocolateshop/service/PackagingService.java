package com.web.chocolateshop.service;

import com.web.chocolateshop.model.Packaging;

import java.util.List;

public interface PackagingService {
    List<Packaging> findAll();
    List<Packaging> findActive();
    Packaging findOne(Long id);

    Packaging create(Packaging p);
    Packaging update(Long id, Packaging p);
    void delete(Long id);
}