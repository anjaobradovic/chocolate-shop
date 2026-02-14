package com.web.chocolateshop.service.impl;

import com.web.chocolateshop.dao.LoyaltyCardDao;
import com.web.chocolateshop.dao.OrderDao;
import com.web.chocolateshop.model.*;
import com.web.chocolateshop.service.OrderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Optional;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderDao orderDao;
    private final LoyaltyCardDao loyaltyCardDao;

    public OrderServiceImpl(OrderDao orderDao, LoyaltyCardDao loyaltyCardDao) {
        this.orderDao = orderDao;
        this.loyaltyCardDao = loyaltyCardDao;
    }

    @Override
    @Transactional
    public Order checkout(User customer, Cart cart, int pointsToUse) {
        if (customer == null || cart == null || cart.isEmpty()) return null;

        LocalDate today = LocalDate.now();

        // kartica (ako postoji)
        Optional<LoyaltyCard> cardOpt = loyaltyCardDao.findByCustomerId(customer.getId());
        LoyaltyCard card = cardOpt.orElse(null);

        int usablePoints = 0;
        if (card != null && card.isActive()) {
            usablePoints = clamp(pointsToUse, 0, 10);
            usablePoints = Math.min(usablePoints, card.getPoints());
        }

        int discountPercent = usablePoints * 5; // 1 bod = 5%

        Order order = new Order();
        order.setCustomer(customer);
        order.setLoyaltyCard(card);
        order.setPointsUsed(usablePoints);
        order.setDiscountPercent(discountPercent);

        BigDecimal subtotal = BigDecimal.ZERO;

        for (CartItem ci : cart.getItems()) {
            if (ci == null || ci.getProduct() == null) continue;

            Product p = ci.getProduct();
            int qty = ci.getQuantity();
            if (qty <= 0) continue;

            // snapshot cijena (sa product popustom ako je aktivan)
            BigDecimal unitPrice = BigDecimal
                    .valueOf((double) p.getDiscountedPrice(today))
                    .setScale(2, RoundingMode.HALF_UP);

            BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(qty)).setScale(2, RoundingMode.HALF_UP);

            OrderItem oi = new OrderItem();
            oi.setProduct(p);
            oi.setQuantity(qty);
            oi.setUnitPrice(unitPrice);
            oi.setLineTotal(lineTotal);

            order.addItem(oi);
            subtotal = subtotal.add(lineTotal);
        }

        if (order.getItems().isEmpty()) return null;

        // total nakon loyalty popusta
        BigDecimal discountAmount = subtotal
                .multiply(BigDecimal.valueOf(discountPercent))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        BigDecimal total = subtotal.subtract(discountAmount);
        if (total.compareTo(BigDecimal.ZERO) < 0) total = BigDecimal.ZERO;

        order.setTotalPrice(total);

        // Poeni se ažuriraju samo ako kartica postoji
        if (card != null && card.isActive()) {
            // 5000 din = 1 bod (računamo na osnovu total-a)
            int pointsEarned = total
                    .divide(BigDecimal.valueOf(5000), 0, RoundingMode.FLOOR)
                    .intValue();

            order.setPointsEarned(pointsEarned);

            int newPoints = card.getPoints() - usablePoints + pointsEarned;
            if (newPoints < 0) newPoints = 0;

            card.setPoints(newPoints);
            loyaltyCardDao.save(card);
        }

        return orderDao.save(order);
    }

    private int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }
}
