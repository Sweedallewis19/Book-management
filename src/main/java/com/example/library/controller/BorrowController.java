package com.example.library.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.example.library.service.BorrowService;
import com.example.library.mapper.BorrowRecordMapper;
import com.example.library.dto.BorrowRecordDTO;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/borrow")
@RequiredArgsConstructor
public class BorrowController {

    private final BorrowService borrowService;
    private final BorrowRecordMapper borrowRecordMapper;

    @PostMapping("/{bookId}/borrow")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public BorrowRecordDTO borrowBook(@PathVariable UUID bookId,
                                      org.springframework.security.core.Authentication authentication) {
        String username = authentication.getName();
        return borrowRecordMapper.toDTO(borrowService.borrowBook(bookId, username));
    }

    @PostMapping("/{bookId}/return")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public BorrowRecordDTO returnBook(@PathVariable UUID bookId,
                                      org.springframework.security.core.Authentication authentication) {
        String username = authentication.getName();
        return borrowRecordMapper.toDTO(borrowService.returnBook(bookId, username));
    }

    @PostMapping("/by-name/{bookName}/borrow")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public BorrowRecordDTO borrowBookByName(@PathVariable String bookName,
                                            org.springframework.security.core.Authentication authentication) {
        String username = authentication.getName();
        return borrowRecordMapper.toDTO(borrowService.borrowBookByName(bookName, username));
    }

    @PostMapping("/by-name/{bookName}/return")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public BorrowRecordDTO returnBookByName(@PathVariable String bookName,
                                            org.springframework.security.core.Authentication authentication) {
        String username = authentication.getName();
        return borrowRecordMapper.toDTO(borrowService.returnBookByName(bookName, username));
    }

    @GetMapping("/my-borrows")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public List<BorrowRecordDTO> getMyBorrows(org.springframework.security.core.Authentication authentication) {
        String username = authentication.getName();
        return borrowRecordMapper.toDTOList(borrowService.getMyBorrows(username));
    }

    @GetMapping("/my-history")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public List<BorrowRecordDTO> getMyHistory(org.springframework.security.core.Authentication authentication) {
        String username = authentication.getName();
        return borrowRecordMapper.toDTOList(borrowService.getMyHistory(username));
    }

    @GetMapping("/overdue")
    @PreAuthorize("hasAnyRole('ADMIN', 'AUTHOR')")
    public List<BorrowRecordDTO> getOverdueBorrows(org.springframework.security.core.Authentication authentication) {
        String username = authentication.getName();
        return borrowRecordMapper.toDTOList(borrowService.getOverdueBorrows(username));
    }

    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('ADMIN', 'AUTHOR')")
    public List<BorrowRecordDTO> getAllBorrows(org.springframework.security.core.Authentication authentication) {
        String username = authentication.getName();
        return borrowRecordMapper.toDTOList(borrowService.getAllBorrows(username));
    }
}
