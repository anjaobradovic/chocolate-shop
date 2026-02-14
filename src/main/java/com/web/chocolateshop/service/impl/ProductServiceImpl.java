package com.web.chocolateshop.service.impl;

import com.web.chocolateshop.dao.ProductDao;
import com.web.chocolateshop.dto.ProductSearchCriteria;
import com.web.chocolateshop.model.Product;
import com.web.chocolateshop.service.ProductService;
import com.web.chocolateshop.spec.ProductSpecifications;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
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

    // CREATE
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

        // discount validation
        if (product.getDiscountPercent() != null || product.getDiscountUntil() != null) {
            if (product.getDiscountPercent() == null || product.getDiscountUntil() == null) {
                throw new RuntimeException("Ako postavljaš akciju, moraš unijeti i procenat i datum važenja.");
            }
            int p = product.getDiscountPercent();
            if (p < 1 || p > 100)
                throw new RuntimeException("Popust mora biti 1-100.");
            if (product.getDiscountUntil().isBefore(LocalDate.now()))
                throw new RuntimeException("Akcija ne može važiti u prošlosti.");
        }

        return productDao.save(product);
    }

    // DISCOUNT
    @Override
    public List<Product> findActiveDiscountProducts(LocalDate today) {
        return productDao.findActiveDiscountProducts(today);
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

    // SEARCH + SORT
    @Override
    public List<Product> search(ProductSearchCriteria c, boolean isAdmin) {

        Specification<Product> spec = Specification.where(null);

        if (isAdmin && c.getCode() != null && !c.getCode().isBlank()) {
            spec = spec.and(ProductSpecifications.codeEquals(c.getCode().trim()));
        }

        if (c.getName() != null && !c.getName().isBlank()) {
            spec = spec.and(ProductSpecifications.nameLike(c.getName().trim()));
        }

        if (c.getCategoryId() != null) {
            spec = spec.and(ProductSpecifications.categoryIdEquals(c.getCategoryId()));
        }

        if (c.getFactoryName() != null && !c.getFactoryName().isBlank()) {
            spec = spec.and(ProductSpecifications.factoryNameLike(c.getFactoryName().trim()));
        }

        if (c.getMinPrice() != null) {
            spec = spec.and(ProductSpecifications.priceGte(c.getMinPrice()));
        }

        if (c.getMaxPrice() != null) {
            spec = spec.and(ProductSpecifications.priceLte(c.getMaxPrice()));
        }

        if (c.getMinQty() != null) {
            spec = spec.and(ProductSpecifications.quantityGte(c.getMinQty()));
        }

        // SORT preko JPA
        Sort sort = buildSort(c, isAdmin);
        List<Product> results = productDao.findAll(spec, sort);

        // SIMILAR PRODUCTS
        boolean wantsSimilar = Boolean.TRUE.equals(c.getSimilar());

        if (wantsSimilar && c.getCategoryId() == null &&
                c.getName() != null && !c.getName().isBlank()) {

            var baseOpt = productDao.findFirstByNameIgnoreCase(c.getName().trim());
            if (baseOpt.isPresent()) {
                Long catId = baseOpt.get().getCategory().getId();

                results = results.stream()
                        .filter(p -> p.getCategory() != null &&
                                p.getCategory().getId().equals(catId))
                        .filter(p -> !p.getId().equals(baseOpt.get().getId()))
                        .toList();
            }
        }

        return results;
    }

    // JPA SORT
    private Sort buildSort(ProductSearchCriteria c, boolean isAdmin) {

        String sortBy = (c.getSortBy() == null) ? "" : c.getSortBy().trim();
        String dir = (c.getDir() == null) ? "asc" : c.getDir().trim().toLowerCase();

        if (sortBy.isBlank()) {
            return Sort.unsorted();
        }

        Sort.Direction direction =
                dir.equals("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;

        String property = switch (sortBy) {
            case "name" -> "name";
            case "price" -> "price";
            case "quantity" -> "quantity";
            case "factory" -> "factory.name";
            case "category" -> "category.name";
            case "code" -> (isAdmin ? "code" : "name");
            default -> "name";
        };

        return Sort.by(direction, property);
    }

    // IN-MEMORY SORT (za inicijalne akcije)
    public List<Product> sortInMemory(List<Product> list,
                                      ProductSearchCriteria c,
                                      boolean isAdmin) {

        String sortBy = c.getSortBy();
        if (sortBy == null || sortBy.isBlank()) return list;

        String dir = (c.getDir() == null) ? "asc" : c.getDir().toLowerCase();
        boolean desc = dir.equals("desc");

        Comparator<Product> comparator = switch (sortBy) {
            case "name" -> Comparator.comparing(Product::getName, String.CASE_INSENSITIVE_ORDER);
            case "price" -> Comparator.comparing(Product::getPrice);
            case "quantity" -> Comparator.comparing(Product::getQuantity);
            case "factory" -> Comparator.comparing(p -> p.getFactory().getName(), String.CASE_INSENSITIVE_ORDER);
            case "category" -> Comparator.comparing(p -> p.getCategory().getName(), String.CASE_INSENSITIVE_ORDER);
            case "code" -> isAdmin
                    ? Comparator.comparing(p -> p.getCode() == null ? "" : p.getCode(), String.CASE_INSENSITIVE_ORDER)
                    : Comparator.comparing(Product::getName, String.CASE_INSENSITIVE_ORDER);
            default -> Comparator.comparing(Product::getName, String.CASE_INSENSITIVE_ORDER);
        };

        if (desc) comparator = comparator.reversed();

        return list.stream().sorted(comparator).toList();
    }
}
