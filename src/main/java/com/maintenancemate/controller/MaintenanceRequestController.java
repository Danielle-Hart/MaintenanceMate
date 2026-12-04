package com.maintenancemate.controller;

import com.maintenancemate.model.MaintenanceRequest;
import com.maintenancemate.service.MaintenanceRequestService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/requests")
public class MaintenanceRequestController {

    private final MaintenanceRequestService service;

    public MaintenanceRequestController(
            MaintenanceRequestService service) {
        this.service = service;
    }

    // READ: Show requests
    @GetMapping
    public String listRequests(Model model, Authentication auth) {

        model.addAttribute("requests", service.getRequests(auth));
        model.addAttribute("isManager", service.isManager(auth));

        return "requests";
    }

    // CREATE: Display form
    @GetMapping("/new")
    public String newRequest(Model model) {

        model.addAttribute("request", new MaintenanceRequest());
        model.addAttribute("editing", false);

        return "request-form";
    }

    // CREATE: Save request
    @PostMapping
    public String createRequest(
            @Valid @ModelAttribute("request") MaintenanceRequest request,
            BindingResult result,
            Authentication auth,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            model.addAttribute("editing", false);
            return "request-form";
        }

        service.createRequest(request, auth);

        redirectAttributes.addFlashAttribute(
                "success", "Maintenance request submitted!");

        return "redirect:/requests";
    }

    // UPDATE: Display edit form
    @GetMapping("/{id}/edit")
    public String editRequest(
            @PathVariable Long id,
            Authentication auth,
            Model model) {

        MaintenanceRequest request =
                service.findAuthorizedRequest(id, auth);

        model.addAttribute("request", request);
        model.addAttribute("editing", true);
        model.addAttribute("isManager", service.isManager(auth));

        return "request-form";
    }

    // UPDATE: Save changes
    @PostMapping("/{id}/edit")
    public String updateRequest(
            @PathVariable Long id,
            @Valid @ModelAttribute("request") MaintenanceRequest form,
            BindingResult result,
            Authentication auth,
            Model model,
            RedirectAttributes redirectAttributes) {

        service.findAuthorizedRequest(id, auth);

        if (result.hasErrors()) {
            form.setId(id);
            model.addAttribute("editing", true);
            model.addAttribute("isManager", service.isManager(auth));
            return "request-form";
        }

        service.updateRequest(id, form, auth);

        redirectAttributes.addFlashAttribute(
                "success", "Maintenance request updated!");

        return "redirect:/requests";
    }

    // DELETE: Remove request
    @PostMapping("/{id}/delete")
    public String deleteRequest(
            @PathVariable Long id,
            Authentication auth,
            RedirectAttributes redirectAttributes) {

        service.deleteRequest(id, auth);

        redirectAttributes.addFlashAttribute(
                "success", "Maintenance request deleted!");

        return "redirect:/requests";
    }
}