
package com.warrantyvault.service.impl;

import java.time.LocalDate;

import org.springframework.stereotype.Service;

import com.warrantyvault.dto.DashboardResponse;
import com.warrantyvault.repository.ProductRepository;
import com.warrantyvault.service.DashboardService;

@Service
public class DashboardServiceImpl implements DashboardService {

    private final ProductRepository productRepository;

    public DashboardServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public DashboardResponse getDashboardData(Long userId) {

        LocalDate today = LocalDate.now();
        LocalDate next30Days = today.plusDays(30);

        // Count all products
        long totalProducts =
                productRepository.countByUserId(userId);

        // Count expired warranties
        long expiredWarranties =
                productRepository.countByUserIdAndWarrantyExpiryDateBefore(
                        userId, today);

        // Count warranties expiring within 30 days
        long expiringSoon =
                productRepository.countByUserIdAndWarrantyExpiryDateBetween(
                        userId, today, next30Days);

        // Remaining products have active warranties
        long activeWarranties =
                totalProducts - expiredWarranties - expiringSoon;

        DashboardResponse response = new DashboardResponse();

        response.setTotalProducts(totalProducts);
        response.setActiveWarranties(activeWarranties);
        response.setExpiringSoon(expiringSoon);
        response.setExpiredWarranties(expiredWarranties);

        return response;
    }
}
