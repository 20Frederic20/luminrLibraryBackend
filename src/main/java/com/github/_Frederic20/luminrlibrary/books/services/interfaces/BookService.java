package com.github._Frederic20.luminrlibrary.books.services.interfaces;

import com.github._Frederic20.luminrlibrary.books.dtos.requests.CreateBookRequest;
import com.github._Frederic20.luminrlibrary.books.dtos.requests.UpdateBookRequest;
import com.github._Frederic20.luminrlibrary.books.dtos.responses.BookResponse;
import com.github._Frederic20.luminrlibrary.common.pagination.PageRequestDTO;
import com.github._Frederic20.luminrlibrary.common.pagination.PageResponseDTO;

import java.util.UUID;

public interface BookService {
    PageResponseDTO<BookResponse> getAllBooks(
            String title,
            String isbn,
            UUID categoryId,
            UUID publisherId,
            UUID authorId,
            PageRequestDTO pageRequest
    );
    BookResponse getBookById(UUID id);
    BookResponse createBook(CreateBookRequest request);
    BookResponse updateBook(UUID id, UpdateBookRequest request);
    void softDeleteBook(UUID id);
}
