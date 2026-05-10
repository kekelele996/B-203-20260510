package com.example.tourism.controller;

import com.example.tourism.entity.Announcement;
import com.example.tourism.repository.AnnouncementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/announcements")
@CrossOrigin(origins = "*")
public class AnnouncementController {

    @Autowired
    private AnnouncementRepository announcementRepository;

    @GetMapping
    public List<Announcement> getAllAnnouncements() {
        return announcementRepository.findAll();
    }

    @PostMapping
    public Announcement createAnnouncement(@RequestBody Announcement announcement) {
        return announcementRepository.save(announcement);
    }

    @GetMapping("/{id}")
    public Announcement getAnnouncementById(@PathVariable Long id) {
        return announcementRepository.findById(id).orElse(null);
    }

    @PutMapping("/{id}")
    public Announcement updateAnnouncement(@PathVariable Long id, @RequestBody Announcement announcementDetails) {
        Announcement announcement = announcementRepository.findById(id).orElse(null);
        if (announcement != null) {
            announcement.setTitle(announcementDetails.getTitle());
            announcement.setContent(announcementDetails.getContent());
            announcement.setPublishTime(announcementDetails.getPublishTime());
            announcement.setIsTop(announcementDetails.getIsTop());
            announcement.setCategory(announcementDetails.getCategory());
            return announcementRepository.save(announcement);
        }
        return null;
    }

    @DeleteMapping("/{id}")
    public void deleteAnnouncement(@PathVariable Long id) {
        announcementRepository.deleteById(id);
    }
}
