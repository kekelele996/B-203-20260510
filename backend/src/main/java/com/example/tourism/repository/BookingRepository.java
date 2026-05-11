package com.example.tourism.repository;

import com.example.tourism.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByUserId(Long userId);
    
    @org.springframework.transaction.annotation.Transactional
    @org.springframework.data.jpa.repository.Modifying
    void deleteByItemIdAndItemType(Long itemId, String itemType);

    @org.springframework.data.jpa.repository.Query("SELECT SUM(b.price) FROM Booking b WHERE b.status IN ('paid', 'refund_pending')")
    Double sumEffectiveRevenue();

    @org.springframework.data.jpa.repository.Query("SELECT SUM(b.price) FROM Booking b WHERE b.paidTime >= :start AND b.paidTime < :end")
    Double sumPaidPriceBetween(LocalDateTime start, LocalDateTime end);

    @org.springframework.data.jpa.repository.Query("SELECT SUM(b.price) FROM Booking b WHERE b.status = 'refunded' AND b.refundTime >= :start AND b.refundTime < :end")
    Double sumRefundedPriceBetween(LocalDateTime start, LocalDateTime end);

    List<Booking> findByBookingTimeAfter(LocalDateTime time);
}
