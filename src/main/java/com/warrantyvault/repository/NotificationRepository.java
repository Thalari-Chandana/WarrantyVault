package com.warrantyvault.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.warrantyvault.entity.Notification;

public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    List<Notification> findByUser_IdOrderByCreatedAtDesc(Long userId);

    List<Notification> findByUser_IdAndReadFalseOrderByCreatedAtDesc(Long userId);

    long countByUser_IdAndReadFalse(Long userId);

    boolean existsByDedupeKey(String dedupeKey);

    Optional<Notification> findByDedupeKey(String dedupeKey);

    List<Notification> findByEmailSentFalse();
}