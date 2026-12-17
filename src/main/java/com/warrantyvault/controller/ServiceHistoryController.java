package com.warrantyvault.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.warrantyvault.dto.ServiceHistoryRequest;
import com.warrantyvault.dto.ServiceHistoryResponse;
import com.warrantyvault.entity.User;
import com.warrantyvault.repository.UserRepository;
import com.warrantyvault.service.ServiceHistoryService;

@RestController
@RequestMapping("/api/products/{productId}/service-history")
public class ServiceHistoryController {

    private final ServiceHistoryService serviceHistoryService;
    private final UserRepository userRepository;

    public ServiceHistoryController(
            ServiceHistoryService serviceHistoryService,
            UserRepository userRepository) {

        this.serviceHistoryService = serviceHistoryService;
        this.userRepository = userRepository;
    }

    // Get logged-in user's ID
    private Long getLoggedInUserId(Authentication authentication) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        return user.getId();
    }

    // Add service record
    @PostMapping
    public ResponseEntity<ServiceHistoryResponse> addServiceRecord(
            @PathVariable Long productId,
            Authentication authentication,
            @Valid @RequestBody ServiceHistoryRequest request) {

        Long userId = getLoggedInUserId(authentication);

        ServiceHistoryResponse saved =
                serviceHistoryService.addServiceRecord(
                        productId, userId, convertToResponse(request));

        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // Get all service records
    @GetMapping
    public ResponseEntity<List<ServiceHistoryResponse>> getServiceRecords(
            @PathVariable Long productId,
            Authentication authentication) {

        Long userId = getLoggedInUserId(authentication);

        List<ServiceHistoryResponse> records =
                serviceHistoryService.getServiceHistory(productId, userId);

        return ResponseEntity.ok(records);
    }

    // Update service record
    @PutMapping("/{serviceId}")
    public ResponseEntity<ServiceHistoryResponse> updateServiceRecord(
            @PathVariable Long productId,
            @PathVariable Long serviceId,
            Authentication authentication,
            @Valid @RequestBody ServiceHistoryRequest request) {

        Long userId = getLoggedInUserId(authentication);

        ServiceHistoryResponse updated =
                serviceHistoryService.updateServiceRecord(
                        serviceId, userId, convertToResponse(request));

        return ResponseEntity.ok(updated);
    }

    // Delete service record
    @DeleteMapping("/{serviceId}")
    public ResponseEntity<Void> deleteServiceRecord(
            @PathVariable Long productId,
            @PathVariable Long serviceId,
            Authentication authentication) {

        Long userId = getLoggedInUserId(authentication);

        serviceHistoryService.deleteServiceRecord(serviceId, userId);

        return ResponseEntity.noContent().build();
    }

    // Convert request DTO to response DTO
    private ServiceHistoryResponse convertToResponse(
            ServiceHistoryRequest request) {

        ServiceHistoryResponse response = new ServiceHistoryResponse();

        response.setServiceType(request.getServiceType());
        response.setDescription(request.getDescription());
        response.setServiceDate(request.getServiceDate());
        response.setServiceCost(request.getServiceCost());
        response.setServiceCenter(request.getServiceCenter());

        return response;
    }
}