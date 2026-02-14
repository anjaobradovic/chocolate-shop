package com.web.chocolateshop.dto;

public class ProductSearchCriteria {

    private String name;
    private Long categoryId;
    private String factoryName;
    private Float minPrice;
    private Float maxPrice;
    private Integer minQty;

    // SORTIRANJE
    private String sortBy;
    private String dir;

    // admin-only
    private String code;


    private Boolean similar;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }

    public String getFactoryName() { return factoryName; }
    public void setFactoryName(String factoryName) { this.factoryName = factoryName; }

    public Float getMinPrice() { return minPrice; }
    public void setMinPrice(Float minPrice) { this.minPrice = minPrice; }

    public Float getMaxPrice() { return maxPrice; }
    public void setMaxPrice(Float maxPrice) { this.maxPrice = maxPrice; }

    public Integer getMinQty() { return minQty; }
    public void setMinQty(Integer minQty) { this.minQty = minQty; }

    public String getSortBy() { return sortBy; }
    public void setSortBy(String sortBy) { this.sortBy = sortBy; }

    public String getDir() { return dir; }
    public void setDir(String dir) { this.dir = dir; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public Boolean getSimilar() { return similar; }
    public void setSimilar(Boolean similar) { this.similar = similar; }
}
