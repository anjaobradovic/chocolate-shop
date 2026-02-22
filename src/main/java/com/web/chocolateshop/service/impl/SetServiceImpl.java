package com.web.chocolateshop.service.impl;

import com.web.chocolateshop.dao.ProductDao;
import com.web.chocolateshop.dao.ProductSetDao;
import com.web.chocolateshop.dao.SetTemplateDao;
import com.web.chocolateshop.dao.UserDao;
import com.web.chocolateshop.model.Product;
import com.web.chocolateshop.model.ProductSet;
import com.web.chocolateshop.model.ProductSetSlot;
import com.web.chocolateshop.model.SetTemplate;
import com.web.chocolateshop.model.User;
import com.web.chocolateshop.service.SetService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class SetServiceImpl implements SetService {

    private final SetTemplateDao setTemplateDao;
    private final ProductSetDao productSetDao;
    private final ProductDao productDao;
    private final UserDao userDao;

    public SetServiceImpl(SetTemplateDao setTemplateDao,
                          ProductSetDao productSetDao,
                          ProductDao productDao,
                          UserDao userDao) {
        this.setTemplateDao = setTemplateDao;
        this.productSetDao = productSetDao;
        this.productDao = productDao;
        this.userDao = userDao;
    }

    @Override
    public List<SetTemplate> listActiveTemplates() {
        return setTemplateDao.findByActiveTrueOrderByRowsAscColsAsc();
    }

    private static BigDecimal s2(BigDecimal x) {
        if (x == null) return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        return x.setScale(2, RoundingMode.HALF_UP);
    }

    @Transactional
    @Override
    public ProductSet createDraft(Long templateId, Long customerId) {
        if (templateId == null) throw new IllegalArgumentException("Template not found.");
        if (customerId == null) throw new IllegalArgumentException("Not logged in.");

        SetTemplate t = setTemplateDao.findById(templateId).orElse(null);
        if (t == null || !t.isActive()) throw new IllegalArgumentException("Template not available.");

        User u = userDao.findById(customerId).orElse(null);
        if (u == null) throw new IllegalArgumentException("User not found.");

        ProductSet ps = new ProductSet();
        ps.setTemplate(t);
        ps.setCustomer(u);
        ps.setStatus(ProductSet.Status.DRAFT);
        ps.setSlots(new ArrayList<>());

        int n = Math.max(1, t.getRows() * t.getCols());
        for (int i = 0; i < n; i++) {
            ProductSetSlot slot = new ProductSetSlot();
            slot.setProductSet(ps);
            slot.setPosition(i);
            slot.setProduct(null);
            ps.getSlots().add(slot);
        }

        ps.setTotalPrice(s2(t.getBasePrice()));
        return productSetDao.save(ps);
    }

    @Override
    public ProductSet getDraftForEdit(Long setId, Long customerId) {
        ProductSet ps = productSetDao.findByIdFull(setId).orElse(null);
        if (ps == null) return null;
        if (ps.getCustomer() == null || ps.getCustomer().getId() != customerId) return null;
        if (ps.getStatus() != ProductSet.Status.DRAFT && ps.getStatus() != ProductSet.Status.READY) return null;
        return ps;
    }

    private BigDecimal computeTotal(ProductSet ps) {
        LocalDate today = LocalDate.now();
        BigDecimal total = s2(ps.getTemplate().getBasePrice());
        for (ProductSetSlot s : ps.getSlots()) {
            if (s.getProduct() != null) {
                Product p = s.getProduct();
                total = total.add(s2(p.getDiscountedPrice(today)));
            }
        }
        return s2(total);
    }

    @Transactional
    @Override
    public ProductSet setSlotProduct(Long setId, Long customerId, int position, Long productId) {
        ProductSet ps = productSetDao.findByIdFull(setId).orElse(null);
        if (ps == null) throw new IllegalArgumentException("Set not found.");
        if (ps.getCustomer() == null || ps.getCustomer().getId() != customerId) throw new IllegalArgumentException("Forbidden.");
        if (ps.getStatus() != ProductSet.Status.DRAFT && ps.getStatus() != ProductSet.Status.READY) throw new IllegalArgumentException("Invalid set status.");

        Product p = null;
        if (productId != null) {
            p = productDao.findById(productId).orElse(null);
            if (p == null) throw new IllegalArgumentException("Product not found.");
            if (p.getQuantity() <= 0) throw new IllegalArgumentException("Product sold out.");
        }

        ProductSetSlot target = null;
        for (ProductSetSlot s : ps.getSlots()) {
            if (s.getPosition() == position) { target = s; break; }
        }
        if (target == null) throw new IllegalArgumentException("Slot not found.");

        target.setProduct(p);

        ps.setTotalPrice(computeTotal(ps));

        boolean allFilled = true;
        for (ProductSetSlot s : ps.getSlots()) {
            if (s.getProduct() == null) { allFilled = false; break; }
        }
        ps.setStatus(allFilled ? ProductSet.Status.READY : ProductSet.Status.DRAFT);

        return productSetDao.save(ps);
    }

    @Transactional
    @Override
    public ProductSet markReady(Long setId, Long customerId) {
        ProductSet ps = productSetDao.findByIdFull(setId).orElse(null);
        if (ps == null) throw new IllegalArgumentException("Set not found.");
        if (ps.getCustomer() == null || ps.getCustomer().getId() != customerId) throw new IllegalArgumentException("Forbidden.");

        for (ProductSetSlot s : ps.getSlots()) {
            if (s.getProduct() == null) throw new IllegalArgumentException("Fill all slots.");
        }

        ps.setStatus(ProductSet.Status.READY);
        ps.setTotalPrice(computeTotal(ps));
        return productSetDao.save(ps);
    }
}