package com.github._Frederic20.luminrlibrary.books.dtos.requests;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateBookRequest {

    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "ISBN is required")
    private String isbn;

    private String description;

    private LocalDate publicationDate;

    @Min(value = 0, message = "Quantity must be positive or zero")
    private int quantity;

    @NotNull(message = "Category ID is required")
    private UUID categoryId;

    @NotNull(message = "Publisher ID is required")
    private UUID publisherId;

    private Set<UUID> authorIds;
}
