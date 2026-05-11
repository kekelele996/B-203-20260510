package com.example.tourism.controller;

import com.example.tourism.entity.Booking;
import com.example.tourism.repository.BookingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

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
    public ResponseEntity<?> updateBooking(@PathVariable Long id, @RequestBody Booking details) {
        Booking booking = bookingRepository.findById(id).orElse(null);
        if (booking == null) {
            return ResponseEntity.notFound().build();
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
        return ResponseEntity.ok(bookingRepository.save(booking));
    }

    @PostMapping("/{id}/refund")
    public ResponseEntity<?> applyRefund(@PathVariable Long id, @RequestBody Map<String, String> body) {
        Booking booking = bookingRepository.findById(id).orElse(null);
        if (booking == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "订单不存在"));
        }
        if (!"paid".equals(booking.getStatus())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "只有已支付订单可以申请退款"));
        }
        String reason = body.get("reason");
        if (reason == null || reason.trim().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "请填写退款原因"));
        }
        booking.setStatus("refund_pending");
        booking.setRefundReason(reason.trim());
        bookingRepository.save(booking);
        return ResponseEntity.ok(booking);
    }

    @PutMapping("/{id}/refund-review")
    public ResponseEntity<?> reviewRefund(@PathVariable Long id, @RequestBody Map<String, String> body) {
        Booking booking = bookingRepository.findById(id).orElse(null);
        if (booking == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "订单不存在"));
        }
        if (!"refund_pending".equals(booking.getStatus())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "该订单不在退款审核状态"));
        }
        String action = body.get("action");
        if ("approve".equals(action)) {
            booking.setStatus("refunded");
            booking.setRefundTime(LocalDateTime.now());
        } else if ("reject".equals(action)) {
            booking.setStatus("paid");
            booking.setRefundReason(null);
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "无效的审核操作"));
        }
        bookingRepository.save(booking);
        return ResponseEntity.ok(booking);
    }
}
