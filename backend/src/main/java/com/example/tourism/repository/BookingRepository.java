package com.example.tourism.repository;

import com.example.tourism.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByUserId(Long userId);
    
    @org.springframework.transaction.annotation.Transactional
    @org.springframework.data.jpa.repository.Modifying
    void deleteByItemIdAndItemType(Long itemId, String itemType);

    @org.springframework.data.jpa.repository.Query("SELECT SUM(b.price) FROM Booking b WHERE b.status = :status")
    Double sumPriceByStatus(String status);
    
    List<Booking> findByBookingTimeAfter(java.time.LocalDateTime time);
    
    List<Booking> findByStatus(String status);
    
    @org.springframework.data.jpa.repository.Query("SELECT SUM(b.price) FROM Booking b WHERE b.status = 'paid' AND b.paidTime >= :startOfDay")
    Double sumPaidPriceByPaidTimeAfter(java.time.LocalDateTime startOfDay);
    
    @org.springframework.data.jpa.repository.Query("SELECT SUM(b.price) FROM Booking b WHERE b.status = 'refunded' AND b.refundProcessTime >= :startOfDay")
    Double sumRefundedPriceByRefundProcessTimeAfter(java.time.LocalDateTime startOfDay);
}
