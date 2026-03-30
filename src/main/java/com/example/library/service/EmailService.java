package com.example.library.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import com.example.library.entity.BorrowRecord;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    public void sendOverdueNotification(String toEmail, String username, List<BorrowRecord> overdueRecords) {
        if (toEmail == null || toEmail.isBlank()) {
            log.warn("No email found for user: {}", username);
            return;
        }

        StringBuilder body = new StringBuilder();
        body.append("Hello ").append(username).append(",\n\n");
        body.append("You have the following overdue books:\n\n");

        for (BorrowRecord record : overdueRecords) {
            body.append("- Book: ").append(record.getBook().getName()).append("\n");
            body.append("  Due Date: ").append(record.getDueDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))).append("\n");
            body.append("  Fine: ").append(record.getFine() != null ? record.getFine() : "Calculating...").append("\n\n");
        }

        body.append("Please return them as soon as possible.\n\n");
        body.append("Regards,\nLibrary Management System");

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Library Overdue Notification");
        message.setText(body.toString());

        try {
            mailSender.send(message);
            log.info("Overdue notification sent to {} ({})", username, toEmail);
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", toEmail, e.getMessage());
            throw new RuntimeException("Failed to send email to " + toEmail + ": " + e.getMessage(), e);
        }
    }
}
