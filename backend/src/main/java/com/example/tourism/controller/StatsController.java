package com.example.tourism.controller;

import com.example.tourism.entity.Attraction;
import com.example.tourism.entity.Booking;
import com.example.tourism.repository.AnnouncementRepository;
import com.example.tourism.repository.AttractionRepository;
import com.example.tourism.repository.BookingRepository;
import com.example.tourism.repository.HotelRepository;
import com.example.tourism.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/stats")
public class StatsController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private AttractionRepository attractionRepository;

    @Autowired
    private HotelRepository hotelRepository;

    @Autowired
    private AnnouncementRepository announcementRepository;

    @GetMapping("/summary")
    public Map<String, Object> getSummary() {
        Map<String, Object> summary = new HashMap<>();

        // Total Users
        long totalUsers = userRepository.count();
        summary.put("totalUsers", totalUsers);

        // Today's Orders
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        List<Booking> todayBookings = bookingRepository.findByBookingTimeAfter(startOfDay);
        summary.put("todayOrders", todayBookings.size());

        // Total Revenue (Paid minus Refunded)
        Double paidRevenue = bookingRepository.sumPaidRevenue();
        Double refundedRevenue = bookingRepository.sumRefundedRevenue();
        double totalRevenue = (paidRevenue != null ? paidRevenue : 0.0) - (refundedRevenue != null ? refundedRevenue : 0.0);
        summary.put("totalRevenue", totalRevenue);

        // Today's Revenue (Paid minus Refunded today)
        LocalDateTime startOfDayRevenue = LocalDate.now().atStartOfDay();
        Double todayPaid = bookingRepository.sumPaidRevenueAfter(startOfDayRevenue);
        Double todayRefunded = bookingRepository.sumRefundedRevenueAfter(startOfDayRevenue);
        double todayRevenue = (todayPaid != null ? todayPaid : 0.0) - (todayRefunded != null ? todayRefunded : 0.0);
        summary.put("todayRevenue", todayRevenue);

        // New Attractions
        long totalAttractions = attractionRepository.count();
        summary.put("newAttractions", totalAttractions);

        // Total Hotels
        long totalHotels = hotelRepository.count();
        summary.put("totalHotels", totalHotels);

        return summary;
    }

    @GetMapping("/announcement-summary")
    public Map<String, Object> getAnnouncementSummary() {
        Map<String, Object> result = new HashMap<>();
        LocalDateTime start = LocalDate.now().minusDays(6).atStartOfDay();
        long weekly = announcementRepository.countByPublishTimeAfter(start);
        long activity = announcementRepository.countByCategory("Activity");
        long notification = announcementRepository.countByCategory("Notification");
        result.put("weeklyUpdates", weekly);
        result.put("upcomingActivities", activity);
        result.put("importantNotices", notification);
        return result;
    }

    @GetMapping("/visit-trend")
    public Map<String, Object> getVisitTrend() {
        Map<String, Object> result = new HashMap<>();

        // Last 7 days
        LocalDate today = LocalDate.now();
        List<String> dates = new ArrayList<>();

        // Prepare date labels
        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            dates.add(date.format(DateTimeFormatter.ofPattern("MM-dd")));
        }

        // Fetch recent bookings
        LocalDateTime sevenDaysAgo = today.minusDays(6).atStartOfDay();
        List<Booking> recentBookings = bookingRepository.findByBookingTimeAfter(sevenDaysAgo);

        // Group by date
        Map<String, Long> countsByDate = recentBookings.stream()
            .collect(Collectors.groupingBy(
                b -> b.getBookingTime().toLocalDate().format(DateTimeFormatter.ofPattern("MM-dd")),
                Collectors.counting()
            ));

        // Map to counts list matching dates list
        List<Integer> counts = dates.stream()
            .map(date -> countsByDate.getOrDefault(date, 0L).intValue())
            .collect(Collectors.toList());

        result.put("dates", dates);
        result.put("counts", counts);
        return result;
    }

    @GetMapping("/attraction-category")
    public List<Map<String, Object>> getAttractionCategory() {
        List<Attraction> attractions = attractionRepository.findAll();

        Map<String, Long> categoryCounts = attractions.stream()
            .collect(Collectors.groupingBy(
                a -> a.getCategory() == null ? "其他" : a.getCategory(),
                Collectors.counting()
            ));

        List<Map<String, Object>> result = new ArrayList<>();
        categoryCounts.forEach((category, count) -> {
            Map<String, Object> item = new HashMap<>();
            String displayName = translateCategory(category);
            item.put("name", displayName);
            item.put("value", count);
            result.add(item);
        });

        return result;
    }

    private String translateCategory(String category) {
        if (category == null) return "其他";
        switch (category.toLowerCase()) {
            case "nature": return "自然风光";
            case "culture": return "人文古迹";
            case "theme": return "主题公园";
            case "museum": return "博物馆";
            case "others": return "其他";
            default: return category;
        }
    }
}
