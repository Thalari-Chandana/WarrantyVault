
package com.warrantyvault.service.impl;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.warrantyvault.entity.Notification;
import com.warrantyvault.entity.Product;
import com.warrantyvault.repository.NotificationRepository;
import com.warrantyvault.repository.ProductRepository;
import com.warrantyvault.service.EmailService;

@Service
public class WarrantyReminderScheduler {

    private final ProductRepository productRepository;
    private final NotificationRepository notificationRepository;
    private final EmailService emailService;

    public WarrantyReminderScheduler(
            ProductRepository productRepository,
            NotificationRepository notificationRepository,
            EmailService emailService) {

        this.productRepository = productRepository;
        this.notificationRepository = notificationRepository;
        this.emailService = emailService;
    }

    // Runs every day at 8:00 AM Indian time
    @Scheduled(
    	    cron = "0 0 8 * * *",
    	    zone = "Asia/Kolkata"
    	)
    public void checkWarrantyExpiries() {

        LocalDate today = LocalDate.now();

        // First retry emails that were not sent earlier
        retryPendingEmails(today);

        // Check warranties expiring in 30, 7 and 1 days
        List<LocalDate> expiryDates = List.of(
            today.plusDays(30),
            today.plusDays(7),
            today.plusDays(1)
        );

        List<Product> products =
                productRepository.findByWarrantyExpiryDateIn(expiryDates);

        for (Product product : products) {

            LocalDate expiryDate = product.getWarrantyExpiryDate();

            int daysLeft = (int) ChronoUnit.DAYS.between(
                    today, expiryDate);

            String dedupeKey = product.getId()
                    + ":" + daysLeft
                    + ":" + expiryDate;

            // Prevent duplicate notifications
            if (notificationRepository.existsByDedupeKey(dedupeKey)) {
                continue;
            }

            Notification notification = new Notification();

            notification.setUser(product.getUser());
            notification.setProduct(product);

            notification.setNotificationType("WARRANTY_EXPIRY");
            notification.setReminderType("WARRANTY_EXPIRY_" + daysLeft);
            notification.setDedupeKey(dedupeKey);

            notification.setMessage(
                    "Your warranty for "
                    + product.getProductName()
                    + " expires in "
                    + daysLeft
                    + " days ("
                    + expiryDate
                    + ")."
            );

            notification.setRead(false);
            notification.setEmailSent(false);

            // Save in-app notification first
            Notification saved =
                    notificationRepository.save(notification);

            // Send email
            sendEmail(saved, daysLeft);
        }
    }

    // Retry notifications whose emails are still pending
    private void retryPendingEmails(LocalDate today) {

        List<Notification> pendingNotifications =
                notificationRepository.findByEmailSentFalse();

        for (Notification notification : pendingNotifications) {

            if (notification.getProduct() == null
                    || notification.getUser() == null) {
                continue;
            }

            LocalDate expiryDate =
                    notification.getProduct().getWarrantyExpiryDate();

            if (expiryDate == null || expiryDate.isBefore(today)) {
                continue;
            }

            int daysLeft = (int) ChronoUnit.DAYS.between(
                    today, expiryDate);

            sendEmail(notification, daysLeft);
        }
    }

    private void sendEmail(
            Notification notification, int daysLeft) {

        try {

            String email = notification.getUser().getEmail();

            if (email == null || email.isBlank()) {
                return;
            }

            emailService.sendWarrantyReminder(
                    email,
                    notification.getProduct().getProductName(),
                    notification.getProduct().getWarrantyExpiryDate(),
                    daysLeft
            );

            notification.setEmailSent(true);

            notificationRepository.save(notification);

            System.out.println(
                    "Warranty reminder email sent: "
                    + notification.getDedupeKey()
            );

        } catch (Exception e) {

            System.err.println(
                    "Failed to send warranty reminder: "
                    + notification.getDedupeKey()
            );

            e.printStackTrace();
        }
    }
}
