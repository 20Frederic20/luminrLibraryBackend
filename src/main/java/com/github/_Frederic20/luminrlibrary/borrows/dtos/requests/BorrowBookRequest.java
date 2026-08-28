package com.github._Frederic20.luminrlibrary.borrows.dtos.requests;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BorrowBookRequest {

    @NotNull(message = "Book ID is required")
    private UUID bookId;

    // Optional user ID, if set by an administrator (or defaults to the logged-in user)
    private UUID userId;
}
