package com.web.chocolateshop.model;

import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name="factories")
public class Factory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, unique = true)
    private int tin;


    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @ManyToOne
    @JoinColumn(name = "location_id", nullable = false)
    private Location location;

    public Factory() {}

    public Factory(String name, int tin, String imageUrl, Location location) {
        this.name = name;
        this.tin = tin;
        this.imageUrl = imageUrl;
        this.location = location;
    }

    public Factory(Long id, String name, int tin, String imageUrl, Location location) {
        this.id = id;
        this.name = name;
        this.tin = tin;
        this.imageUrl = imageUrl;
        this.location = location;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Factory factory = (Factory) o;
        return Objects.equals(id, factory.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getTin() { return tin; }
    public void setTin(int tin) { this.tin = tin; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public Location getLocation() { return location; }
    public void setLocation(Location location) { this.location = location; }

    @Override
    public String toString() {
        return "Factory [id=" + id + ", name=" + name + ", tin=" + tin +
                ", imageUrl=" + imageUrl +
                ", location=" + (location != null ? location.getId() : null) + "]";
    }
}
