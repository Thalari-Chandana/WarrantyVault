package com.warrantyvault.service;

import java.util.List;

import com.warrantyvault.dto.ServiceHistoryResponse;

public interface ServiceHistoryService {

    // Add a service record
    ServiceHistoryResponse addServiceRecord(
            Long productId,
            Long userId,
            ServiceHistoryResponse request);

    // Get service records
    List<ServiceHistoryResponse> getServiceHistory(
            Long productId,
            Long userId);

    // Update a service record
    ServiceHistoryResponse updateServiceRecord(
            Long serviceId,
            Long userId,
            ServiceHistoryResponse request);

    // Delete a service record
    void deleteServiceRecord(
            Long serviceId,
            Long userId);
}