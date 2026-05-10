package com.example.tourism.controller;

import com.example.tourism.entity.Attraction;
import com.example.tourism.repository.AttractionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/attractions")
@CrossOrigin(origins = "*")
public class AttractionController {

    @Autowired
    private AttractionRepository attractionRepository;

    @Autowired
    private com.example.tourism.repository.BookingRepository bookingRepository;

    @GetMapping
    public List<Attraction> getAllAttractions() {
        return attractionRepository.findAll();
    }

    @PostMapping
    public Attraction createAttraction(@RequestBody Attraction attraction) {
        return attractionRepository.save(attraction);
    }

    @GetMapping("/{id}")
    public Attraction getAttractionById(@PathVariable Long id) {
        return attractionRepository.findById(id).orElse(null);
    }

    @PutMapping("/{id}")
    public Attraction updateAttraction(@PathVariable Long id, @RequestBody Attraction attractionDetails) {
        Attraction attraction = attractionRepository.findById(id).orElse(null);
        if (attraction != null) {
            attraction.setName(attractionDetails.getName());
            attraction.setDescription(attractionDetails.getDescription());
            attraction.setLocation(attractionDetails.getLocation());
            attraction.setPrice(attractionDetails.getPrice());
            attraction.setImageUrl(attractionDetails.getImageUrl());
            attraction.setRating(attractionDetails.getRating());
            attraction.setCategory(attractionDetails.getCategory());
            return attractionRepository.save(attraction);
        }
        return null;
    }

    @DeleteMapping("/{id}")
    public void deleteAttraction(@PathVariable Long id) {
        bookingRepository.deleteByItemIdAndItemType(id, "attraction");
        attractionRepository.deleteById(id);
    }
}
