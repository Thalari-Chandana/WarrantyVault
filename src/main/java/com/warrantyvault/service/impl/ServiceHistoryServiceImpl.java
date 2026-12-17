package com.warrantyvault.service.impl;

import java.util.List;
import java.util.Objects;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.warrantyvault.dto.ServiceHistoryResponse;
import com.warrantyvault.entity.Product;
import com.warrantyvault.entity.ServiceHistory;
import com.warrantyvault.repository.ProductRepository;
import com.warrantyvault.repository.ServiceHistoryRepository;
import com.warrantyvault.service.ServiceHistoryService;

@Service
@Transactional
public class ServiceHistoryServiceImpl implements ServiceHistoryService {

    private final ServiceHistoryRepository serviceHistoryRepository;
    private final ProductRepository productRepository;

    public ServiceHistoryServiceImpl(
            ServiceHistoryRepository serviceHistoryRepository,
            ProductRepository productRepository) {
        this.serviceHistoryRepository = serviceHistoryRepository;
        this.productRepository = productRepository;
    }

    @Override
    public ServiceHistoryResponse addServiceRecord(
            Long productId, Long userId, ServiceHistoryResponse request) {

        Product product = getUserProduct(productId, userId);

        ServiceHistory history = new ServiceHistory();
        history.setServiceType(request.getServiceType());
        history.setDescription(request.getDescription());
        history.setServiceDate(request.getServiceDate());
        history.setServiceCost(request.getServiceCost());
        history.setServiceCenter(request.getServiceCenter());
        history.setProduct(product);

        return convertToResponse(serviceHistoryRepository.save(history));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServiceHistoryResponse> getServiceHistory(
            Long productId, Long userId) {

        getUserProduct(productId, userId);

        return serviceHistoryRepository
                .findByProductIdOrderByServiceDateDesc(productId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Override
    public ServiceHistoryResponse updateServiceRecord(
            Long serviceId, Long userId, ServiceHistoryResponse request) {

        ServiceHistory history = serviceHistoryRepository.findById(serviceId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Service record not found"));

        checkOwnership(history, userId);

        history.setServiceType(request.getServiceType());
        history.setDescription(request.getDescription());
        history.setServiceDate(request.getServiceDate());
        history.setServiceCost(request.getServiceCost());
        history.setServiceCenter(request.getServiceCenter());

        return convertToResponse(serviceHistoryRepository.save(history));
    }

    @Override
    public void deleteServiceRecord(Long serviceId, Long userId) {

        ServiceHistory history = serviceHistoryRepository.findById(serviceId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Service record not found"));

        checkOwnership(history, userId);
        serviceHistoryRepository.delete(history);
    }

    private Product getUserProduct(Long productId, Long userId) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Product not found"));

        if (!Objects.equals(product.getUser().getId(), userId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "You do not own this product");
        }

        return product;
    }

    private void checkOwnership(ServiceHistory history, Long userId) {

        if (!Objects.equals(history.getProduct().getUser().getId(), userId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot access this service record");
        }
    }

    private ServiceHistoryResponse convertToResponse(ServiceHistory history) {

        ServiceHistoryResponse response = new ServiceHistoryResponse();
        response.setId(history.getId());
        response.setServiceType(history.getServiceType());
        response.setDescription(history.getDescription());
        response.setServiceDate(history.getServiceDate());
        response.setServiceCost(history.getServiceCost());
        response.setServiceCenter(history.getServiceCenter());
        response.setCreatedAt(history.getCreatedAt());

        return response;
    }
}