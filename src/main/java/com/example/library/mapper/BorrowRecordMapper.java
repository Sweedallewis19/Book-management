package com.example.library.mapper;

import com.example.library.dto.BorrowRecordDTO;
import com.example.library.entity.BorrowRecord;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface BorrowRecordMapper {

    default BorrowRecordDTO toDTO(BorrowRecord borrowRecord) {
        return BorrowRecordDTO.builder()
                .id(borrowRecord.getId())
                .username(borrowRecord.getUser().getUsername())
                .bookId(borrowRecord.getBook().getId())
                .bookName(borrowRecord.getBook().getName())
                .borrowDate(borrowRecord.getBorrowDate())
                .dueDate(borrowRecord.getDueDate())
                .returnDate(borrowRecord.getReturnDate())
                .fine(borrowRecord.getFine())
                .isOverdue(borrowRecord.isOverdue())
                .build();
    }

    default List<BorrowRecordDTO> toDTOList(List<BorrowRecord> borrowRecords) {
        if (borrowRecords == null) return null;
        return borrowRecords.stream().map(this::toDTO).toList();
    }
}
