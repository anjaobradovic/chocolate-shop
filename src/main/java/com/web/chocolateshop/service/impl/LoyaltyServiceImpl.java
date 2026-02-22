package com.web.chocolateshop.service.impl;

import com.web.chocolateshop.dao.LoyaltyCardDao;
import com.web.chocolateshop.dao.LoyaltyCardRequestDao;
import com.web.chocolateshop.model.LoyaltyCard;
import com.web.chocolateshop.model.LoyaltyCardRequest;
import com.web.chocolateshop.model.User;
import com.web.chocolateshop.model.enums.LoyaltyRequestStatus;
import com.web.chocolateshop.service.LoyaltyService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class LoyaltyServiceImpl implements LoyaltyService {

    private final LoyaltyCardDao loyaltyCardDao;
    private final LoyaltyCardRequestDao requestDao;

    public LoyaltyServiceImpl(LoyaltyCardDao loyaltyCardDao, LoyaltyCardRequestDao requestDao) {
        this.loyaltyCardDao = loyaltyCardDao;
        this.requestDao = requestDao;
    }

    @Override
    @Transactional
    public LoyaltyCardRequest requestCard(User customer) {
        if (customer == null) return null;

        // već ima karticu -> nema zahtjeva
        if (loyaltyCardDao.existsByCustomerId(customer.getId())) return null;

        // već ima pending -> ne pravimo novi
        if (requestDao.existsByCustomerIdAndStatus(customer.getId(), LoyaltyRequestStatus.PENDING)) return null;

        LoyaltyCardRequest req = new LoyaltyCardRequest();
        req.setCustomer(customer);
        req.setStatus(LoyaltyRequestStatus.PENDING);
        req.setCreatedAt(LocalDateTime.now());

        return requestDao.save(req);
    }

    @Override
    public List<LoyaltyCardRequest> pendingRequests() {
        return requestDao.findByStatus(LoyaltyRequestStatus.PENDING);
    }

    @Override
    @Transactional
    public boolean approveRequest(Long requestId, User admin) {
        LoyaltyCardRequest req = requestDao.findById(requestId).orElse(null);
        if (req == null || req.getStatus() != LoyaltyRequestStatus.PENDING) return false;

        // kreiraj karticu ako ne postoji
        if (!loyaltyCardDao.existsByCustomerId(req.getCustomer().getId())) {
            LoyaltyCard card = new LoyaltyCard();
            card.setCustomer(req.getCustomer());
            card.setPoints(5);         // welcome points
            card.setDiscountPercent(0);
            card.setActive(true);
            loyaltyCardDao.save(card);
        }

        req.setStatus(LoyaltyRequestStatus.APPROVED);
        req.setResolvedAt(LocalDateTime.now());
        req.setAdmin(admin);

        requestDao.save(req);
        return true;
    }

    @Override
    @Transactional
    public boolean rejectRequest(Long requestId, User admin, String note) {
        LoyaltyCardRequest req = requestDao.findById(requestId).orElse(null);
        if (req == null || req.getStatus() != LoyaltyRequestStatus.PENDING) return false;

        req.setStatus(LoyaltyRequestStatus.REJECTED);
        req.setResolvedAt(LocalDateTime.now());
        req.setAdmin(admin);
        req.setNote(note);

        requestDao.save(req);
        return true;
    }
    @Override
    public LoyaltyCard getCardForCustomer(long customerId) {
        return loyaltyCardDao.findByCustomerId(customerId).orElse(null);
    }

    @Override
    public boolean hasPendingRequest(long customerId) {
        return requestDao.existsByCustomerIdAndStatus(customerId, LoyaltyRequestStatus.PENDING);
    }

}
