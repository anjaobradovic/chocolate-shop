package com.web.chocolateshop.service;

import java.math.BigDecimal;

public interface SettingsService {
    BigDecimal getPersonalizationBasePrice();
    void setPersonalizationBasePrice(BigDecimal price);
}