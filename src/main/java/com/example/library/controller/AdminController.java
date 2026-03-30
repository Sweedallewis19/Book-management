package com.example.library.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.example.library.service.BorrowService;
import com.example.library.service.EmailService;
import com.example.library.repository.UserRepository;
import com.example.library.entity.BorrowRecord;
import com.example.library.entity.User;
import com.example.library.mapper.BorrowRecordMapper;
import com.example.library.dto.BorrowRecordDTO;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final BorrowService borrowService;
    private final EmailService emailService;
    private final UserRepository userRepository;
    private final BorrowRecordMapper borrowRecordMapper;

    @GetMapping("/borrows/{username}")
    public List<BorrowRecordDTO> getAllBorrowsByUser(@PathVariable String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        List<BorrowRecord> records = borrowService.getMyHistory(username);
        return borrowRecordMapper.toDTOList(records);
    }

    @GetMapping("/overdues")
    public List<BorrowRecordDTO> getAllOverdues() {
        List<BorrowRecord> all = borrowService.getAllActiveOverdues();
        return borrowRecordMapper.toDTOList(all);
    }

    @PostMapping("/notify/{username}")
    public String notifyUser(@PathVariable String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        List<BorrowRecord> overdue = borrowService.getUserOverdueBorrows(username);
        if (overdue.isEmpty()) {
            return "No overdue books for user: " + username;
        }
        emailService.sendOverdueNotification(user.getEmail(), username, overdue);
        return "Notification sent to " + username;
    }

    @PostMapping("/notify-all")
    public String notifyAllOverdue() {
        List<BorrowRecord> allOverdue = borrowService.getAllActiveOverdues();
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
        return "Notifications sent to " + notified + " users";
    }
}
