package com.warrantyvault.repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.warrantyvault.entity.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByUserId(Long userId);

    List<Product> findByProductNameContainingIgnoreCase(String productName);

    long countByUserId(Long userId);

    long countByUserIdAndWarrantyExpiryDateBefore(
            Long userId, LocalDate date);

    long countByUserIdAndWarrantyExpiryDateBetween(
            Long userId,
            LocalDate startDate,
            LocalDate endDate);

    // Find products expiring on selected dates
    List<Product> findByWarrantyExpiryDateIn(
            Collection<LocalDate> expiryDates);
}