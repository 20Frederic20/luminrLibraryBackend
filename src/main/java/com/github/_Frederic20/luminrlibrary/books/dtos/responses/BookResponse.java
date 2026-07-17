package com.github._Frederic20.luminrlibrary.books.dtos.responses;

import com.github._Frederic20.luminrlibrary.authors.dtos.responses.AuthorResponse;
import com.github._Frederic20.luminrlibrary.categories.dtos.responses.CategoryResponse;
import com.github._Frederic20.luminrlibrary.publishers.dtos.responses.PublisherResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookResponse {
    private UUID id;
    private String title;
    private String isbn;
    private String description;
    private LocalDate publicationDate;
    private int quantity;
    private int availableQuantity;
    private CategoryResponse category;
    private PublisherResponse publisher;
    private List<AuthorResponse> authors;
}
