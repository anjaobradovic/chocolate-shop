package com.web.chocolateshop.service.impl;

import com.web.chocolateshop.dao.ProductDao;
import com.web.chocolateshop.dto.ProductSearchCriteria;
import com.web.chocolateshop.model.Product;
import com.web.chocolateshop.service.ProductService;
import com.web.chocolateshop.spec.ProductSpecifications;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductDao productDao;

    public ProductServiceImpl(ProductDao productDao) {
        this.productDao = productDao;
    }

    @Override
    public List<Product> findAll() {
        return productDao.findAll();
    }

    @Override
    public Product getById(Long id) {
        return productDao.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found: " + id));
    }

    @Override
    public Product create(Product product) {

        if (product.getCode() != null && !product.getCode().isBlank()) {
            product.setCode(product.getCode().trim());
            if (productDao.existsByCodeIgnoreCase(product.getCode())) {
                throw new RuntimeException("Product with same code already exists");
            }
        }

        if (productDao.existsByNameIgnoreCase(product.getName())) {
            throw new RuntimeException("Product with same name already exists");
        }

        // discount validation (ako se unese bilo šta od toga)
        if (product.getDiscountPercent() != null || product.getDiscountUntil() != null) {
            if (product.getDiscountPercent() == null || product.getDiscountUntil() == null) {
                throw new RuntimeException("Ako postavljaš akciju, moraš unijeti i procenat i datum važenja.");
            }
            int p = product.getDiscountPercent();
            if (p < 1 || p > 100) throw new RuntimeException("Popust mora biti 1-100.");
            if (product.getDiscountUntil().isBefore(LocalDate.now())) {
                throw new RuntimeException("Akcija ne može važiti u prošlosti.");
            }
        }

        return productDao.save(product);
    }


    @Override
    public List<Product> findActiveDiscountProducts(LocalDate today) {
        return productDao.findActiveDiscountProducts(today);
    }

    @Override
    public List<Product> search(ProductSearchCriteria c, boolean isAdmin) {
        Specification<Product> spec = Specification.where(null);

        // ADMIN: code
        if (isAdmin && c.getCode() != null && !c.getCode().isBlank()) {
            spec = spec.and(ProductSpecifications.codeEquals(c.getCode().trim()));
        }

        // name
        if (c.getName() != null && !c.getName().isBlank()) {
            spec = spec.and(ProductSpecifications.nameLike(c.getName().trim()));
        }

        // category
        if (c.getCategoryId() != null) {
            spec = spec.and(ProductSpecifications.categoryIdEquals(c.getCategoryId()));
        }

        // factory name
        if (c.getFactoryName() != null && !c.getFactoryName().isBlank()) {
            spec = spec.and(ProductSpecifications.factoryNameLike(c.getFactoryName().trim()));
        }

        // price range
        if (c.getMinPrice() != null) {
            spec = spec.and(ProductSpecifications.priceGte(c.getMinPrice()));
        }
        if (c.getMaxPrice() != null) {
            spec = spec.and(ProductSpecifications.priceLte(c.getMaxPrice()));
        }

        // availability
        if (c.getMinQty() != null) {
            spec = spec.and(ProductSpecifications.quantityGte(c.getMinQty()));
        }

        // "Traži slične proizvode": po kategoriji proizvoda koji je unesen po nazivu (ako postoji)
        boolean wantsSimilar = Boolean.TRUE.equals(c.getSimilar());
        if (wantsSimilar) {
            if (c.getCategoryId() != null) {
                // već imamo kategoriju -> to je "sličnost"
            } else if (c.getName() != null && !c.getName().isBlank()) {
                productDao.findFirstByNameIgnoreCase(c.getName().trim()).ifPresent(base -> {
                    // spec = spec AND category(base.category)
                    // Spec se ne može mijenjati iz lambda bez wrappera, pa radimo fallback:
                });
                // Fallback: ako želiš "slične", a nije izabrana kategorija, najbolje je korisniku reći da izabere kategoriju
                // (Ali zahtjev kaže da može izostaviti parametre, pa ostavljamo bez dodatnog filtera ako ne možemo odrediti kategoriju.)
            }
        }

        List<Product> results = productDao.findAll(spec);

        // Ako wantsSimilar i imamo name koji tačno postoji -> dodatno filtriraj na kategoriju tog proizvoda
        if (wantsSimilar && c.getCategoryId() == null && c.getName() != null && !c.getName().isBlank()) {
            var baseOpt = productDao.findFirstByNameIgnoreCase(c.getName().trim());
            if (baseOpt.isPresent()) {
                Long catId = baseOpt.get().getCategory().getId();
                results = results.stream()
                        .filter(p -> p.getCategory() != null && p.getCategory().getId() != null && p.getCategory().getId().equals(catId))
                        .filter(p -> baseOpt.get().getId() == null || !p.getId().equals(baseOpt.get().getId()))
                        .toList();
            }
        }

        return results;
    }

    @Override
    public Product setDiscount(Long productId, int percent, LocalDate until) {
        if (percent < 1 || percent > 100) {
            throw new RuntimeException("Discount percent must be between 1 and 100");
        }
        if (until == null || until.isBefore(LocalDate.now())) {
            throw new RuntimeException("Discount until date must be today or later");
        }

        Product p = getById(productId);
        p.setDiscountPercent(percent);
        p.setDiscountUntil(until);
        return productDao.save(p);
    }

    @Override
    public Product clearDiscount(Long productId) {
        Product p = getById(productId);
        p.setDiscountPercent(null);
        p.setDiscountUntil(null);
        return productDao.save(p);
    }
}
