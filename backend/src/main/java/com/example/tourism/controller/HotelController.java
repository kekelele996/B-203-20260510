package com.example.tourism.controller;

import com.example.tourism.entity.Hotel;
import com.example.tourism.repository.HotelRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/hotels")
@CrossOrigin(origins = "*")
public class HotelController {

    @Autowired
    private HotelRepository hotelRepository;

    @Autowired
    private com.example.tourism.repository.BookingRepository bookingRepository;

    @GetMapping
    public List<Hotel> getAllHotels() {
        return hotelRepository.findAll();
    }

    @PostMapping
    public Hotel createHotel(@RequestBody Hotel hotel) {
        return hotelRepository.save(hotel);
    }

    @GetMapping("/{id}")
    public Hotel getHotelById(@PathVariable Long id) {
        return hotelRepository.findById(id).orElse(null);
    }

    @PutMapping("/{id}")
    public Hotel updateHotel(@PathVariable Long id, @RequestBody Hotel hotelDetails) {
        Hotel hotel = hotelRepository.findById(id).orElse(null);
        if (hotel != null) {
            hotel.setName(hotelDetails.getName());
            hotel.setLocation(hotelDetails.getLocation());
            hotel.setPrice(hotelDetails.getPrice());
            hotel.setRating(hotelDetails.getRating());
            hotel.setDescription(hotelDetails.getDescription());
            hotel.setImageUrl(hotelDetails.getImageUrl());
            hotel.setCategory(hotelDetails.getCategory());
            return hotelRepository.save(hotel);
        }
        return null;
    }

    @DeleteMapping("/{id}")
    public void deleteHotel(@PathVariable Long id) {
        bookingRepository.deleteByItemIdAndItemType(id, "hotel");
        hotelRepository.deleteById(id);
    }
}
