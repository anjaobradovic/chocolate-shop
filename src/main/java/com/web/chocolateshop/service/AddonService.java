package com.web.chocolateshop.service;

import com.web.chocolateshop.model.Addon;

import java.util.List;

public interface AddonService {
    List<Addon> findAll();
    List<Addon> findActive();
    Addon findOne(Long id);

    Addon create(Addon a);
    Addon update(Long id, Addon a);
    void delete(Long id);
}