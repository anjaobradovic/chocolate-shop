package com.web.chocolateshop.service.impl;

import com.web.chocolateshop.dao.LoyaltyCardDao;
import com.web.chocolateshop.dao.OrderDao;
import com.web.chocolateshop.dao.ProductDao;
import com.web.chocolateshop.model.*;
import com.web.chocolateshop.service.OrderService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderDao orderDao;
    private final ProductDao productDao;
    private final LoyaltyCardDao loyaltyCardDao;

    public OrderServiceImpl(OrderDao orderDao,
                            ProductDao productDao,
                            LoyaltyCardDao loyaltyCardDao) {
        this.orderDao = orderDao;
        this.productDao = productDao;
        this.loyaltyCardDao = loyaltyCardDao;
    }

    @Override
    public Order findOne(Long id) {
        return orderDao.findById(id).orElse(null);
    }

    @Override
    public Order findOneWithItems(Long orderId) {
        return orderDao.findByIdWithItems(orderId).orElse(null);
    }

    private static BigDecimal s2(BigDecimal x) {
        if (x == null) return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        return x.setScale(2, RoundingMode.HALF_UP);
    }

    private static BigDecimal nz(BigDecimal x) {
        return (x == null) ? BigDecimal.ZERO : x;
    }

    @Transactional
    @Override
    public Order checkout(User customer, Cart cart, int pointsToUse) {

        if (customer == null) throw new IllegalArgumentException("Moraš biti prijavljena.");
        if (cart == null || cart.isEmpty()) throw new IllegalArgumentException("Korpa je prazna.");

        if (pointsToUse < 0) pointsToUse = 0;
        if (pointsToUse > 10) pointsToUse = 10;

        LocalDate today = LocalDate.now();

        Order order = new Order();
        order.setCustomer(customer);
        order.setCreatedAt(LocalDateTime.now());
        order.setItems(new ArrayList<>());

        BigDecimal subtotal = BigDecimal.ZERO;

        for (CartItem it : cart.getItems()) {
            if (it == null || it.getProductId() == null) continue;

            Product p = productDao.findById(it.getProductId())
                    .orElseThrow(() -> new IllegalArgumentException("Proizvod ne postoji."));

            int qty = Math.max(it.getQuantity(), 1);

            if (p.getQuantity() < qty) {
                throw new IllegalArgumentException("Nema dovoljno na stanju za: " + p.getName());
            }

            // ✅ cijena proizvoda (sa popustom)
            BigDecimal unit = s2(p.getDiscountedPrice(today));

            // ✅ personalizacija po 1 komadu
            BigDecimal personalizationFee = s2(nz(it.getPersonalizationFee())); // base fee
            BigDecimal addonsTotal = s2(nz(it.getAddonsTotal()));               // suma dodataka

            BigDecimal perUnitFinal = s2(unit.add(personalizationFee).add(addonsTotal));

            BigDecimal line = s2(perUnitFinal.multiply(BigDecimal.valueOf(qty)));

            OrderItem oi = new OrderItem();
            oi.setOrder(order);
            oi.setProduct(p);
            oi.setQuantity(qty);

            oi.setUnitPrice(unit);

            // ✅ upiši personalizaciju u order item (za prikaz kasnije)
            oi.setAddonNames(it.getAddonNames());
            oi.setPackagingName(it.getPackagingName());
            oi.setPersonalMessage(it.getPersonalMessage());
            oi.setPersonalizationFee(personalizationFee);
            oi.setAddonsTotal(addonsTotal);

            oi.setLineTotal(line);

            order.getItems().add(oi);
            subtotal = subtotal.add(line);
        }

        if (order.getItems().isEmpty())
            throw new IllegalArgumentException("Korpa nema validne stavke.");

        LoyaltyCard card = loyaltyCardDao.findByCustomerId(customer.getId()).orElse(null);

        int used = 0;
        int discountPercent = 0;

        if (pointsToUse > 0) {
            if (card == null) throw new IllegalArgumentException("Nemaš loyalty karticu.");
            if (card.getPoints() < pointsToUse) throw new IllegalArgumentException("Nemaš dovoljno bodova.");

            used = pointsToUse;
            discountPercent = used * 5; // 1 bod = 5%
        }

        BigDecimal multiplier = BigDecimal
                .valueOf(100 - discountPercent)
                .divide(BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP);

        BigDecimal totalAfterDiscount = s2(subtotal.multiply(multiplier));

        int earned = totalAfterDiscount
                .divideToIntegralValue(BigDecimal.valueOf(5000))
                .intValue();

        order.setSubtotal(s2(subtotal));
        order.setDiscountPercent(discountPercent);
        order.setPointsUsed(used);
        order.setPointsEarned(earned);
        order.setTotal(totalAfterDiscount);

        Order saved = orderDao.save(order);

        // smanji zalihe
        for (OrderItem oi : saved.getItems()) {
            Product p = oi.getProduct();
            p.setQuantity(p.getQuantity() - oi.getQuantity());
            productDao.save(p);
        }

        // loyalty update
        if (card != null) {
            card.setPoints(card.getPoints() - used + earned);
            loyaltyCardDao.save(card);
        }

        return saved;
    }

    @Transactional
    @Override
    public Long checkoutFromCart(User customer, Cart cart, int pointsToUse) {
        Order o = checkout(customer, cart, pointsToUse);
        return (o == null) ? null : o.getId();
    }

    @Override
    public List<Order> findForCustomer(Long customerId) {
        return orderDao.findByCustomerIdOrderByCreatedAtDesc(customerId);
    }

    @Override
    public Order findOneForCustomerWithItems(Long orderId, Long customerId) {
        return orderDao.findByIdAndCustomerIdWithItems(orderId, customerId).orElse(null);
    }
}