package com.web.chocolateshop.model;

import jakarta.persistence.*;

import java.util.Objects;


@Entity
@Table(name="factories")
public class Factory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private int tin;

    @Column(nullable = true)
    private String image;

    //foreign key
    @ManyToOne
    @JoinColumn(name = "location_id", nullable = false)
    private Location location;

    public Factory() {}

    public Factory(String name, int tin, String image, Location location) {
        this.name = name;
        this.tin = tin;
        this.image = image;
        this.location = location;
    }

    public Factory(Long id, String name, int tin, String image, Location location) {
        this.id = id;
        this.name = name;
        this.tin = tin;
        this.image = image;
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

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }

    public Location getLocation() { return location; }
    public void setLocation(Location location) { this.location = location; }

    @Override
    public String toString() {
        return "Factory [id=" + id + ", name=" + name + ", tin=" + tin +
                ", location=" + (location != null ? location.getId() : null) + "]";
    }
}
