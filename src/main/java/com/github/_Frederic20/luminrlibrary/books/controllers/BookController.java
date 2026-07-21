package com.github._Frederic20.luminrlibrary.books.controllers;

import com.github._Frederic20.luminrlibrary.books.dtos.requests.CreateBookRequest;
import com.github._Frederic20.luminrlibrary.books.dtos.requests.UpdateBookRequest;
import com.github._Frederic20.luminrlibrary.books.dtos.responses.BookResponse;
import com.github._Frederic20.luminrlibrary.books.services.interfaces.BookService;
import com.github._Frederic20.luminrlibrary.common.pagination.PageRequestDTO;
import com.github._Frederic20.luminrlibrary.common.pagination.PageResponseDTO;
import com.github._Frederic20.luminrlibrary.common.responses.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
@Tag(name = "Books", description = "Endpoints for books management and retrieval")
public class BookController {

    private final BookService bookService;

    @GetMapping
    @Operation(summary = "Get all books (paginated with optional filters)")
    public ResponseEntity<ApiResponse<PageResponseDTO<BookResponse>>> getAllBooks(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String isbn,
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(required = false) UUID publisherId,
            @RequestParam(required = false) UUID authorId,
            @ModelAttribute PageRequestDTO pageRequest
    ) {
        PageResponseDTO<BookResponse> response = bookService.getAllBooks(
                title, isbn, categoryId, publisherId, authorId, pageRequest
        );
        return ResponseEntity.ok(ApiResponse.success(response, "Books retrieved successfully."));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get book by ID")
    public ResponseEntity<ApiResponse<BookResponse>> getBookById(@PathVariable UUID id) {
        BookResponse response = bookService.getBookById(id);
        return ResponseEntity.ok(ApiResponse.success(response, "Book retrieved successfully."));
    }

    @PostMapping
    @Operation(summary = "Create a new book")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<ApiResponse<BookResponse>> createBook(@Valid @RequestBody CreateBookRequest request) {
        BookResponse response = bookService.createBook(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Book created successfully."));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing book")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<ApiResponse<BookResponse>> updateBook(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateBookRequest request
    ) {
        BookResponse response = bookService.updateBook(id, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Book updated successfully."));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Soft delete a book")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Void>> softDeleteBook(@PathVariable UUID id) {
        bookService.softDeleteBook(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Book deleted successfully."));
    }
}
