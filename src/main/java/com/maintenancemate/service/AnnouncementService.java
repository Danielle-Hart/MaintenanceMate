package com.maintenancemate.service;

import com.maintenancemate.model.Announcement;
import com.maintenancemate.repository.AnnouncementRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AnnouncementService {

    private final AnnouncementRepository repository;

    public AnnouncementService(AnnouncementRepository repository) {
        this.repository = repository;
    }

    //READ
    public List<Announcement> getAnnouncements() {
        return repository.findAllByOrderByCreatedAtDesc();
    }

    //CREATE
    public void createAnnouncement(Announcement announcement, String username) {
        announcement.setId(null);
        announcement.setPostedBy(username);
        repository.save(announcement);
    }

    //DELETE
    public void deleteAnnouncement(Long id) {
        repository.deleteById(id);
    }
}