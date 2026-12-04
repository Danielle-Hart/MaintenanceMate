package com.maintenancemate.controller;

import com.maintenancemate.model.Announcement;
import com.maintenancemate.service.AnnouncementService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AnnouncementController {

    private final AnnouncementService service;

    public AnnouncementController(AnnouncementService service) {
        this.service = service;
    }

    // READ: Everyone logged in can view announcements
    @GetMapping("/announcements")
    public String viewAnnouncements(Model model) {
        model.addAttribute("announcements",
                service.getAnnouncements());

        return "announcements";
    }

    // CREATE: Display form
    @GetMapping("/manager/announcements/new")
    public String showForm(Model model) {
        model.addAttribute("announcement", new Announcement());

        return "announcement-form";
    }

    // CREATE: Save announcement
    @PostMapping("/manager/announcements")
    public String create(
            @Valid @ModelAttribute("announcement") Announcement announcement,
            BindingResult result,
            Authentication auth,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "announcement-form";
        }

        service.createAnnouncement(announcement, auth.getName());

        redirectAttributes.addFlashAttribute(
                "success", "Announcement posted!");

        return "redirect:/announcements";
    }

    // DELETE: Remove announcement
    @PostMapping("/manager/announcements/{id}/delete")
    public String delete(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        service.deleteAnnouncement(id);

        redirectAttributes.addFlashAttribute(
                "success", "Announcement deleted.");

        return "redirect:/announcements";
    }
}