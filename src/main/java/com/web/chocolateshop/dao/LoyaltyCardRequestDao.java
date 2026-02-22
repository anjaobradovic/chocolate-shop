package com.web.chocolateshop.dao;

import com.web.chocolateshop.model.LoyaltyCardRequest;
import com.web.chocolateshop.model.enums.LoyaltyRequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LoyaltyCardRequestDao extends JpaRepository<LoyaltyCardRequest, Long> {

    List<LoyaltyCardRequest> findByStatus(LoyaltyRequestStatus status);
    boolean existsByCustomerIdAndStatus(Long customerId, LoyaltyRequestStatus status);


    List<LoyaltyCardRequest> findByCustomerId(Long customerId);

}
