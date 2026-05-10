package com.example.tourism.repository;

import com.example.tourism.entity.Announcement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;

@Repository
public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {
    long countByPublishTimeAfter(LocalDateTime time);
    long countByCategory(String category);
}
