package com.web.chocolateshop.service;

import com.web.chocolateshop.model.LoyaltyCard;
import com.web.chocolateshop.model.LoyaltyCardRequest;
import com.web.chocolateshop.model.User;

import java.util.List;

public interface LoyaltyService {
    LoyaltyCardRequest requestCard(User customer);
    List<LoyaltyCardRequest> pendingRequests();
    LoyaltyCard getCardForCustomer(long customerId);
    boolean hasPendingRequest(long customerId);

    boolean approveRequest(Long requestId, User admin);
    boolean rejectRequest(Long requestId, User admin, String note);
}
