package com.maintenancemate.service;

import com.maintenancemate.model.MaintenanceRequest;
import com.maintenancemate.repository.MaintenanceRequestRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
@Service
public class MaintenanceRequestService {

    private final MaintenanceRequestRepository repository;

    public MaintenanceRequestService(
            MaintenanceRequestRepository repository) {
        this.repository = repository;
    }

    public boolean isManager(Authentication auth) {
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role -> role.equals("ROLE_MANAGER")
                        || role.equals("ROLE_ADMIN"));
    }

    public MaintenanceRequest findAuthorizedRequest(
            Long id, Authentication auth) {

        MaintenanceRequest request = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Request not found"));

        if (!isManager(auth)
                && !auth.getName().equals(request.getSubmittedBy())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Access Denied");
        }

        return request;

    }

    //READ
    public List<MaintenanceRequest> getRequests(Authentication auth) {
        if (isManager(auth)) {
            return repository.findAllByOrderByCreatedAtDesc();
        }

        return repository.findBySubmittedByOrderByCreatedAtDesc(
                auth.getName());
    }

    //CREATE
    public void createRequest(
            MaintenanceRequest request, Authentication auth) {

        request.setId(null);
        request.setSubmittedBy(auth.getName());
        request.setStatus("OPEN");

        repository.save(request);
    }

    //UPDATE
    public void updateRequest(
            Long id, MaintenanceRequest form, Authentication auth) {

        MaintenanceRequest existing = findAuthorizedRequest(id, auth);

        existing.setTitle(form.getTitle());
        existing.setDescription(form.getDescription());
        existing.setApartmentNumber(form.getApartmentNumber());

        //MANAGERS AND ADMINS UPDATE STATUS
        if (isManager(auth) && form.getStatus() != null) {
            String status = form.getStatus();

            if (!List.of("OPEN", "IN_PROGRESS", "COMPLETED").contains(status)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Invalid status");
            }

            existing.setStatus(status);
        }

        repository.save(existing);
    }

    //DELETE
    public void deleteRequest(Long id, Authentication auth) {
        MaintenanceRequest request = findAuthorizedRequest(id, auth);
        repository.delete(request);
    }
}

