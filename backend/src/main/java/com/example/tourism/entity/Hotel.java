package com.example.tourism.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Data
@Table(name = "hotels")
public class Hotel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String name;
    private String location;
    private Double price;
    private Integer rating; // 1-5 stars
    private String description;
    private String imageUrl;
    private String category; // Luxury, Resort, Boutique, Apartment
    private Double distance; // Distance from city center in km
    private String facilities; // Comma separated list of facilities
}
