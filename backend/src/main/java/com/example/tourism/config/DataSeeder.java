package com.example.tourism.config;

import com.example.tourism.entity.Admin;
import com.example.tourism.entity.Announcement;
import com.example.tourism.entity.Attraction;
import com.example.tourism.entity.Hotel;
import com.example.tourism.repository.AdminRepository;
import com.example.tourism.repository.AnnouncementRepository;
import com.example.tourism.repository.AttractionRepository;
import com.example.tourism.repository.BookingRepository;
import com.example.tourism.repository.HotelRepository;
import com.example.tourism.repository.UserRepository;
import com.example.tourism.entity.User;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDateTime;
import java.util.Arrays;

@Configuration
public class DataSeeder {

    @Bean
    public CommandLineRunner initData(
            AdminRepository adminRepository,
            AttractionRepository attractionRepository,
            HotelRepository hotelRepository,
            AnnouncementRepository announcementRepository,
            BookingRepository bookingRepository,
            UserRepository userRepository) {
        return args -> {
            // Initialize Admin
            Admin admin = adminRepository.findByUsername("admin");
            if (admin == null) {
                admin = new Admin();
                admin.setUsername("admin");
                admin.setPassword("123456");
                adminRepository.save(admin);
                System.out.println("Seeded Admin");
            } else if (!"123456".equals(admin.getPassword())) {
                admin.setPassword("123456");
                adminRepository.save(admin);
                System.out.println("Updated Admin Password to 123456");
            }

            // Initialize Test User
            if (userRepository.findByUsername("user1").isEmpty()) {
                User user = new User();
                user.setUsername("user1");
                user.setPassword("123456");
                user.setEmail("user1@example.com");
                user.setPhone("13800000001");
                userRepository.save(user);
                System.out.println("Seeded Test User: user1/123456");
            }

            // Initialize Attractions
            if (attractionRepository.count() == 0) {
                Attraction[] attractions = {
                    createAttraction("神秘山脉", "探索未知的自然奇迹，感受大自然的鬼斧神工。", "北部山区", 120.0, 5, "Nature", "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?q=80&w=800&auto=format&fit=crop"),
                    createAttraction("古老神庙", "穿越千年的历史对话，体验古老文明的智慧。", "历史城区", 80.0, 4, "History", "https://images.unsplash.com/photo-1548013146-72479768bada?q=80&w=800&auto=format&fit=crop"),
                    createAttraction("阳光海滩", "享受阳光沙滩的惬意，放松身心的绝佳去处。", "南部海岸", 0.0, 5, "Nature", "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?q=80&w=800&auto=format&fit=crop"),
                    createAttraction("城市博物馆", "了解城市的过去与现在，感受文化的魅力。", "市中心", 50.0, 4, "Culture", "https://images.unsplash.com/photo-1518998053901-5348d3969104?q=80&w=800&auto=format&fit=crop"),
                    createAttraction("森林公园", "呼吸新鲜空气，亲近大自然的天然氧吧。", "城郊", 30.0, 4, "Nature", "https://images.unsplash.com/photo-1441974231531-c6227db76b6e?q=80&w=800&auto=format&fit=crop")
                };
                attractionRepository.saveAll(Arrays.asList(attractions));
                System.out.println("Seeded Attractions");
            }

            // Initialize Hotels
            if (hotelRepository.count() == 0) {
                Hotel[] hotels = {
                    createHotel("豪华度假酒店", "五星级豪华体验，尽享奢华服务。", "南部海岸", 1500.0, 5, "Luxury", "https://images.unsplash.com/photo-1566073771259-6a8506099945?q=80&w=800&auto=format&fit=crop", 0.5, "Pool,Spa,Gym"),
                    createHotel("城市精品酒店", "位于市中心，交通便利，设计时尚。", "市中心", 800.0, 4, "Boutique", "https://images.unsplash.com/photo-1520250497591-112f2f40a3f4?q=80&w=800&auto=format&fit=crop", 0.0, "Wifi,Restaurant"),
                    createHotel("山景民宿", "依山而建，风景秀丽，体验当地风情。", "北部山区", 400.0, 4, "Homestay", "https://images.unsplash.com/photo-1587061949409-02df41d5e562?q=80&w=800&auto=format&fit=crop", 5.0, "Parking,Breakfast"),
                    createHotel("海滨公寓", "一线海景，家庭出游首选。", "南部海岸", 600.0, 4, "Apartment", "https://images.unsplash.com/photo-1522708323590-d24dbb6b0267?q=80&w=800&auto=format&fit=crop", 0.2, "Kitchen,Balcony"),
                    createHotel("经济快捷酒店", "干净整洁，性价比高。", "商业区", 200.0, 3, "Budget", "https://images.unsplash.com/photo-1611892440504-42a792e24d32?q=80&w=800&auto=format&fit=crop", 1.0, "Wifi")
                };
                hotelRepository.saveAll(Arrays.asList(hotels));
                System.out.println("Seeded Hotels");
            }

            // Initialize Announcements
            if (announcementRepository.count() == 0) {
                Announcement[] announcements = {
                    createAnnouncement("我市荣获'最佳旅游城市'称号", "在近日举行的全球旅游城市评选中，我市凭借优美的自然风光和优质的服务荣获'最佳旅游城市'称号。", LocalDateTime.now().minusDays(18), false, "News"),
                    createAnnouncement("环保旅游倡议书", "我们倡议广大游客在旅游过程中爱护环境，不乱扔垃圾，文明出行，共同守护绿水青山。", LocalDateTime.now().minusDays(22), false, "Notification"),
                    createAnnouncement("夏季夜游活动启动", "为了丰富游客的夜间生活，各大景区将延长开放时间，并推出灯光秀、夜市等精彩活动。", LocalDateTime.now().minusDays(8), false, "Activity"),
                    createAnnouncement("关于防范旅游诈骗的温馨提示", "近期发现有不法分子冒充旅行社工作人员进行诈骗，请广大游客提高警惕，通过正规渠道预订。", LocalDateTime.now().minusDays(12), true, "Notification")
                };
                announcementRepository.saveAll(Arrays.asList(announcements));
                System.out.println("Seeded Announcements");
            }
        };
    }

    private Attraction createAttraction(String name, String desc, String loc, double price, int rating, String cat, String img) {
        Attraction a = new Attraction();
        a.setName(name);
        a.setDescription(desc);
        a.setLocation(loc);
        a.setPrice(price);
        a.setRating(rating);
        a.setCategory(cat);
        a.setImageUrl(img);
        return a;
    }

    private Hotel createHotel(String name, String desc, String loc, double price, int rating, String cat, String img, double distance, String facilities) {
        Hotel h = new Hotel();
        h.setName(name);
        h.setDescription(desc);
        h.setLocation(loc);
        h.setPrice(price);
        h.setRating(rating);
        h.setCategory(cat);
        h.setImageUrl(img);
        h.setDistance(distance);
        h.setFacilities(facilities);
        return h;
    }

    private Announcement createAnnouncement(String title, String content, LocalDateTime time, boolean isTop, String cat) {
        Announcement a = new Announcement();
        a.setTitle(title);
        a.setContent(content);
        a.setPublishTime(time);
        a.setIsTop(isTop);
        a.setCategory(cat);
        return a;
    }
}