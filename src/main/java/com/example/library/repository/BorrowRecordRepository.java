package com.example.library.repository;

import com.example.library.entity.BorrowRecord;
import com.example.library.entity.Book;
import com.example.library.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BorrowRecordRepository extends JpaRepository<BorrowRecord, UUID> {

    Optional<BorrowRecord> findByUserAndBookAndReturnDateIsNull(User user, Book book);

    List<BorrowRecord> findByUserAndReturnDateIsNull(User user);

    List<BorrowRecord> findByUser(User user);

    List<BorrowRecord> findByReturnDateIsNull();

    @Query("SELECT COUNT(br) FROM BorrowRecord br WHERE br.book = :book AND br.returnDate IS NULL")
    int countActiveBorrowsByBook(@Param("book") Book book);

    List<BorrowRecord> findByIsOverdueTrue();
}
