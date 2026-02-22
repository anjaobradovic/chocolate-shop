package com.web.chocolateshop.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Objects;
import com.web.chocolateshop.model.enums.LoyaltyRequestStatus;

@Entity
@Table(name = "loyalty_card_requests")
public class LoyaltyCardRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Ko traži karticu
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private User customer;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private LoyaltyRequestStatus status = LoyaltyRequestStatus.PENDING;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    // Ko je odobrio/odbio (admin) - opciono
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admin_id")
    private User admin;

    @Column(length = 500)
    private String note;

    public LoyaltyCardRequest() {}

    public LoyaltyCardRequest(User customer) {
        this.customer = customer;
        this.status = LoyaltyRequestStatus.PENDING;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof LoyaltyCardRequest)) return false;
        LoyaltyCardRequest that = (LoyaltyCardRequest) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getCustomer() { return customer; }
    public void setCustomer(User customer) { this.customer = customer; }

    public LoyaltyRequestStatus getStatus() { return status; }
    public void setStatus(LoyaltyRequestStatus status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(LocalDateTime resolvedAt) { this.resolvedAt = resolvedAt; }

    public User getAdmin() { return admin; }
    public void setAdmin(User admin) { this.admin = admin; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}
