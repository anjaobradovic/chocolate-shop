package com.web.chocolateshop.dao;

import com.web.chocolateshop.model.LoyaltyCard;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LoyaltyCardDao extends JpaRepository<LoyaltyCard, Long> {

    Optional<LoyaltyCard> findByCustomerId(Long customerId);

    boolean existsByCustomerId(Long customerId);
}
