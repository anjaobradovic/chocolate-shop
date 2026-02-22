package com.web.chocolateshop.service.impl;

import com.web.chocolateshop.dao.AppSettingsDao;
import com.web.chocolateshop.model.AppSettings;
import com.web.chocolateshop.service.SettingsService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class SettingsServiceImpl implements SettingsService {

    private final AppSettingsDao settingsDao;

    public SettingsServiceImpl(AppSettingsDao settingsDao) {
        this.settingsDao = settingsDao;
    }

    private AppSettings getOrCreate() {
        return settingsDao.findById(1L).orElseGet(() -> settingsDao.save(new AppSettings()));
    }

    @Override
    public BigDecimal getPersonalizationBasePrice() {
        return getOrCreate().getPersonalizationBasePrice();
    }

    @Override
    public void setPersonalizationBasePrice(BigDecimal price) {
        AppSettings s = getOrCreate();
        s.setPersonalizationBasePrice(price);
        settingsDao.save(s);
    }
}