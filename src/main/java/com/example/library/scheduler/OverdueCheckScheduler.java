package com.example.library.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import com.example.library.service.BorrowService;
import com.example.library.service.EmailService;
import com.example.library.repository.UserRepository;
import com.example.library.entity.BorrowRecord;
import com.example.library.entity.User;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class OverdueCheckScheduler {

    private final BorrowService borrowService;
    private final EmailService emailService;
    private final UserRepository userRepository;

    @Scheduled(cron = "0 0 0 * * ?")
    public void checkOverdueBorrows() {
        borrowService.checkAndMarkOverdue();

        List<BorrowRecord> allOverdue = borrowService.getAllActiveOverdues();
        if (allOverdue.isEmpty()) {
            log.info("No overdue borrows found.");
            return;
        }

        Map<String, List<BorrowRecord>> byUser = allOverdue.stream()
                .collect(Collectors.groupingBy(r -> r.getUser().getUsername()));

        int notified = 0;
        for (Map.Entry<String, List<BorrowRecord>> entry : byUser.entrySet()) {
            String username = entry.getKey();
            User user = userRepository.findByUsername(username).orElse(null);
            if (user != null && user.getEmail() != null && !user.getEmail().isBlank()) {
                emailService.sendOverdueNotification(user.getEmail(), username, entry.getValue());
                notified++;
            }
        }
        log.info("Overdue check complete. Notified {} users.", notified);
    }
}
