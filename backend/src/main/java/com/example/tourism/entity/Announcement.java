package com.example.tourism.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import java.time.LocalDateTime;
import jakarta.persistence.PrePersist;

@Entity
@Data
@Table(name = "announcements")
public class Announcement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String title;
    private String content;
    private LocalDateTime publishTime;
    private Boolean isTop;
    private String category; // Activity, News, Notification

    @PrePersist
    public void prePersist() {
        if (publishTime == null) {
            publishTime = LocalDateTime.now();
        }
        if (isTop == null) {
            isTop = false;
        }
        if (category == null) {
            category = "Activity";
        }
    }
}
