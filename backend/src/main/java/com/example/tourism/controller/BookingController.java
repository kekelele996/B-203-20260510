package com.example.tourism.controller;

import com.example.tourism.entity.Booking;
import com.example.tourism.repository.BookingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@CrossOrigin(origins = "*")
public class BookingController {

    @Autowired
    private BookingRepository bookingRepository;

    @GetMapping
    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    @PostMapping
    public Booking createBooking(@RequestBody Booking booking) {
        booking.setBookingTime(LocalDateTime.now());
        if (booking.getStatus() == null) {
            booking.setStatus("confirmed");
        }
        return bookingRepository.save(booking);
    }

    @GetMapping("/user/{userId}")
    public List<Booking> getUserBookings(@PathVariable Long userId) {
        return bookingRepository.findByUserId(userId);
    }
    
    @DeleteMapping("/{id}")
    public void deleteBooking(@PathVariable Long id) {
        bookingRepository.deleteById(id);
    }
    
    @PutMapping("/{id}")
    public org.springframework.http.ResponseEntity<?> updateBooking(@PathVariable Long id, @RequestBody Booking details) {
        Booking booking = bookingRepository.findById(id).orElse(null);
        if (booking == null) {
            return org.springframework.http.ResponseEntity.notFound().build();
        }
        if (details.getStatus() != null && !details.getStatus().isEmpty()) {
            String newStatus = details.getStatus();
            booking.setStatus(newStatus);
            if ("paid".equalsIgnoreCase(newStatus)) {
                booking.setPaidTime(LocalDateTime.now());
            }
        }
        if (details.getCheckInDate() != null) {
            booking.setCheckInDate(details.getCheckInDate());
        }
        if (details.getCheckOutDate() != null) {
            booking.setCheckOutDate(details.getCheckOutDate());
        }
        return org.springframework.http.ResponseEntity.ok(bookingRepository.save(booking));
    }

    @PostMapping("/{id}/refund-request")
    public org.springframework.http.ResponseEntity<?> requestRefund(@PathVariable Long id, @RequestBody java.util.Map<String, String> request) {
        Booking booking = bookingRepository.findById(id).orElse(null);
        if (booking == null) {
            return org.springframework.http.ResponseEntity.notFound().build();
        }
        if (!"paid".equalsIgnoreCase(booking.getStatus())) {
            return org.springframework.http.ResponseEntity.badRequest().body("只有已支付的订单才能申请退款");
        }
        String reason = request.get("reason");
        if (reason == null || reason.trim().isEmpty()) {
            return org.springframework.http.ResponseEntity.badRequest().body("请填写退款原因");
        }
        booking.setStatus("refund_pending");
        booking.setRefundReason(reason);
        booking.setRefundRequestTime(LocalDateTime.now());
        return org.springframework.http.ResponseEntity.ok(bookingRepository.save(booking));
    }

    @PostMapping("/{id}/approve-refund")
    public org.springframework.http.ResponseEntity<?> approveRefund(@PathVariable Long id) {
        Booking booking = bookingRepository.findById(id).orElse(null);
        if (booking == null) {
            return org.springframework.http.ResponseEntity.notFound().build();
        }
        if (!"refund_pending".equalsIgnoreCase(booking.getStatus())) {
            return org.springframework.http.ResponseEntity.badRequest().body("该订单没有待审核的退款申请");
        }
        booking.setStatus("refunded");
        booking.setRefundProcessTime(LocalDateTime.now());
        return org.springframework.http.ResponseEntity.ok(bookingRepository.save(booking));
    }

    @PostMapping("/{id}/reject-refund")
    public org.springframework.http.ResponseEntity<?> rejectRefund(@PathVariable Long id, @RequestBody java.util.Map<String, String> request) {
        Booking booking = bookingRepository.findById(id).orElse(null);
        if (booking == null) {
            return org.springframework.http.ResponseEntity.notFound().build();
        }
        if (!"refund_pending".equalsIgnoreCase(booking.getStatus())) {
            return org.springframework.http.ResponseEntity.badRequest().body("该订单没有待审核的退款申请");
        }
        booking.setStatus("paid");
        booking.setRefundProcessTime(LocalDateTime.now());
        return org.springframework.http.ResponseEntity.ok(bookingRepository.save(booking));
    }
}
