package com.warrantyvault.service;

import java.time.LocalDate;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendWarrantyReminder(
            String toEmail,
            String productName,
            LocalDate expiryDate,
            int daysLeft) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(toEmail);
        message.setSubject("Warranty Expiry Reminder - WarrantyVault");

        message.setText(
                "Hello,\n\n"
                + "This is a reminder from WarrantyVault.\n\n"
                + "Your product warranty is expiring soon.\n\n"
                + "Product: " + productName + "\n"
                + "Expiry Date: " + expiryDate + "\n"
                + "Days Remaining: " + daysLeft + "\n\n"
                + "Please check your warranty details.\n\n"
                + "Regards,\n"
                + "WarrantyVault Team"
        );

        mailSender.send(message);
    }
}