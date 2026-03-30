package com.example.library.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.example.library.repository.BorrowRecordRepository;
import com.example.library.repository.BookRepository;
import com.example.library.repository.UserRepository;
import com.example.library.entity.BorrowRecord;
import com.example.library.entity.Book;
import com.example.library.entity.User;
import com.example.library.exception.BookNotAvailableException;
import com.example.library.exception.AlreadyBorrowedException;
import com.example.library.exception.BorrowNotFoundException;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BorrowService {

    private final BorrowRecordRepository borrowRecordRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    public BorrowRecord borrowBook(UUID bookId, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found"));

        Optional<BorrowRecord> existingBorrow = borrowRecordRepository
                .findByUserAndBookAndReturnDateIsNull(user, book);

        if (existingBorrow.isPresent()) {
            throw new AlreadyBorrowedException("You have already borrowed this book");
        }

        int borrowedCopies = borrowRecordRepository.countActiveBorrowsByBook(book);
        if (borrowedCopies >= book.getAvailableCopies()) {
            throw new BookNotAvailableException("No copies available for borrowing");
        }

        BorrowRecord borrowRecord = new BorrowRecord();
        borrowRecord.setUser(user);
        borrowRecord.setBook(book);
        borrowRecord.setDueDate(LocalDateTime.now().plusDays(book.getLoanPeriodDays()));

        return borrowRecordRepository.save(borrowRecord);
    }

    public BorrowRecord returnBook(UUID bookId, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found"));

        BorrowRecord borrowRecord = borrowRecordRepository
                .findByUserAndBookAndReturnDateIsNull(user, book)
                .orElseThrow(() -> new BorrowNotFoundException("Borrow record not found"));

        borrowRecord.setReturnDate(LocalDateTime.now());

        if (borrowRecord.getReturnDate().isAfter(borrowRecord.getDueDate())) {
            long overdueDays = ChronoUnit.DAYS.between(borrowRecord.getDueDate(), borrowRecord.getReturnDate());
            BigDecimal fine = book.getFinePerDay().multiply(BigDecimal.valueOf(overdueDays));
            borrowRecord.setFine(fine);
            borrowRecord.setOverdue(true);
        }

        return borrowRecordRepository.save(borrowRecord);
    }

    public BorrowRecord borrowBookByName(String bookName, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Book book = bookRepository.findByName(bookName)
                .orElseThrow(() -> new RuntimeException("Book not found"));

        Optional<BorrowRecord> existingBorrow = borrowRecordRepository
                .findByUserAndBookAndReturnDateIsNull(user, book);

        if (existingBorrow.isPresent()) {
            throw new AlreadyBorrowedException("You have already borrowed this book");
        }

        int borrowedCopies = borrowRecordRepository.countActiveBorrowsByBook(book);
        if (borrowedCopies >= book.getAvailableCopies()) {
            throw new BookNotAvailableException("No copies available for borrowing");
        }

        BorrowRecord borrowRecord = new BorrowRecord();
        borrowRecord.setUser(user);
        borrowRecord.setBook(book);
        borrowRecord.setDueDate(LocalDateTime.now().plusDays(book.getLoanPeriodDays()));

        return borrowRecordRepository.save(borrowRecord);
    }

    public BorrowRecord returnBookByName(String bookName, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Book book = bookRepository.findByName(bookName)
                .orElseThrow(() -> new RuntimeException("Book not found"));

        BorrowRecord borrowRecord = borrowRecordRepository
                .findByUserAndBookAndReturnDateIsNull(user, book)
                .orElseThrow(() -> new BorrowNotFoundException("Borrow record not found"));

        borrowRecord.setReturnDate(LocalDateTime.now());

        if (borrowRecord.getReturnDate().isAfter(borrowRecord.getDueDate())) {
            long overdueDays = ChronoUnit.DAYS.between(borrowRecord.getDueDate(), borrowRecord.getReturnDate());
            BigDecimal fine = book.getFinePerDay().multiply(BigDecimal.valueOf(overdueDays));
            borrowRecord.setFine(fine);
            borrowRecord.setOverdue(true);
        }

        return borrowRecordRepository.save(borrowRecord);
    }

    public List<BorrowRecord> getMyBorrows(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<BorrowRecord> records = borrowRecordRepository.findByUserAndReturnDateIsNull(user);
        updateOverdueStatus(records);
        return records;
    }

    public List<BorrowRecord> getMyHistory(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<BorrowRecord> records = borrowRecordRepository.findByUser(user);
        updateOverdueStatus(records);
        return records;
    }

    public List<BorrowRecord> getOverdueBorrows(String username) {
        List<BorrowRecord> all = borrowRecordRepository.findAll();
        updateOverdueStatus(all);
        return all.stream()
                .filter(record -> record.isOverdue())
                .filter(record -> record.getBook().getAuthors().stream()
                        .anyMatch(author -> author.getUsername().equals(username)))
                .toList();
    }

    public List<BorrowRecord> getAllBorrows(String username) {
        List<BorrowRecord> all = borrowRecordRepository.findAll();
        updateOverdueStatus(all);
        return all.stream()
                .filter(record -> record.getBook().getAuthors().stream()
                        .anyMatch(author -> author.getUsername().equals(username)))
                .toList();
    }

    private void updateOverdueStatus(List<BorrowRecord> records) {
        LocalDateTime now = LocalDateTime.now();
        for (BorrowRecord record : records) {
            if (record.getReturnDate() == null && record.getDueDate().isBefore(now) && !record.isOverdue()) {
                long overdueDays = ChronoUnit.DAYS.between(record.getDueDate(), now);
                BigDecimal fine = record.getBook().getFinePerDay().multiply(BigDecimal.valueOf(overdueDays));
                record.setFine(fine);
                record.setOverdue(true);
                borrowRecordRepository.save(record);
            }
        }
    }

    
    public List<BorrowRecord> getAllActiveOverdues() {
        List<BorrowRecord> all = borrowRecordRepository.findAll();
        updateOverdueStatus(all);
        return all.stream()
                .filter(record -> record.getReturnDate() == null && record.isOverdue())
                .toList();
    }

    public List<BorrowRecord> getUserOverdueBorrows(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        List<BorrowRecord> records = borrowRecordRepository.findByUserAndReturnDateIsNull(user);
        updateOverdueStatus(records);
        return records.stream()
                .filter(BorrowRecord::isOverdue)
                .toList();
    }

    public void checkAndMarkOverdue() {
        List<BorrowRecord> activeBorrows = borrowRecordRepository.findByReturnDateIsNull();

        for (BorrowRecord record : activeBorrows) {
            if (record.getDueDate().isBefore(LocalDateTime.now()) && !record.isOverdue()) {
                long overdueDays = ChronoUnit.DAYS.between(record.getDueDate(), LocalDateTime.now());
                BigDecimal fine = record.getBook().getFinePerDay().multiply(BigDecimal.valueOf(overdueDays));
                record.setFine(fine);
                record.setOverdue(true);
                borrowRecordRepository.save(record);
            }
        }
    }
}
