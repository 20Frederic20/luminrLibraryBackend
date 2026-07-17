package com.github._Frederic20.luminrlibrary.borrows.dtos.responses;

import com.github._Frederic20.luminrlibrary.books.dtos.responses.BookResponse;
import com.github._Frederic20.luminrlibrary.borrows.enums.BorrowStatus;
import com.github._Frederic20.luminrlibrary.users.dtos.responses.UserResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BorrowResponse {
    private UUID id;
    private UserResponse user;
    private BookResponse book;
    private LocalDateTime borrowDate;
    private LocalDateTime expectedReturnDate;
    private LocalDateTime returnedAt;
    private BorrowStatus status;
}
