package com.web.chocolateshop.model;

import java.util.Objects;
import jakarta.persistence.*;

@Entity
@Table(name = "locations")
public class Location {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String town;

    @Column(nullable = false)
    private String country;

    @Column(nullable = false)
    private String continent;

    // Empty constructor
    public Location() {}

    // Constructor without id
    public Location(String town, String country, String continent) {
        this.town = town;
        this.country = country;
        this.continent = continent;
    }

    // Constructor with id
    public Location(Long id, String town, String country, String continent) {
        this.id = id;
        this.town = town;
        this.country = country;
        this.continent = continent;
    }

    // equals
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Location location = (Location) o;
        return Objects.equals(id, location.id);
    }

    // hashCode
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    // Getters & Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTown() {
        return town;
    }

    public void setTown(String town) {
        this.town = town;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getContinent() {
        return continent;
    }

    public void setContinent(String continent) {
        this.continent = continent;
    }

    @Override
    public String toString() {
        return "Location [id=" + id +
                ", town=" + town +
                ", country=" + country +
                ", continent=" + continent + "]";
    }
}
