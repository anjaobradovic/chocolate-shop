package com.web.chocolateshop.model;

import jakarta.persistence.*;

@Entity
@Table(
        name = "product_set_slots",
        uniqueConstraints = @UniqueConstraint(name = "uk_set_position", columnNames = {"product_set_id", "position"})
)
public class ProductSetSlot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "product_set_id", nullable = false)
    private ProductSet productSet;

    @Column(nullable = false)
    private int position;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    private Product product;

    public ProductSetSlot() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public ProductSet getProductSet() { return productSet; }
    public void setProductSet(ProductSet productSet) { this.productSet = productSet; }

    public int getPosition() { return position; }
    public void setPosition(int position) { this.position = position; }

    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }
}