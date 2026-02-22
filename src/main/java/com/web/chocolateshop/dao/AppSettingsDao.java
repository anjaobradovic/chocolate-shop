package com.web.chocolateshop.dao;

import com.web.chocolateshop.model.AppSettings;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppSettingsDao extends JpaRepository<AppSettings, Long> {}