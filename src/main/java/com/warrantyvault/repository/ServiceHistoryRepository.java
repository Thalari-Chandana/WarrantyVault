package com.warrantyvault.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.warrantyvault.entity.ServiceHistory;

@Repository
public interface ServiceHistoryRepository
        extends JpaRepository<ServiceHistory, Long> {

    List<ServiceHistory> findByProductIdOrderByServiceDateDesc(
            Long productId);
}