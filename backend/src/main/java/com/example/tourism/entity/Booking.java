package com.example.tourism.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "bookings")
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private Long userId;
    private Long itemId;
    private String itemType; // "hotel" or "attraction"
    private String itemName;
    private Double price;
    private String status; // "confirmed", "paid", "cancelled", "refund_pending", "refunded"
    private LocalDateTime bookingTime;
    private LocalDateTime paidTime;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    
    private String refundReason;
    private LocalDateTime refundRequestTime;
    private LocalDateTime refundProcessTime;
}
