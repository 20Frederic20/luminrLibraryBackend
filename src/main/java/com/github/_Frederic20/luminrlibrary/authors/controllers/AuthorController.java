package com.github._Frederic20.luminrlibrary.authors.controllers;

import com.github._Frederic20.luminrlibrary.authors.dtos.requests.AuthorRequest;
import com.github._Frederic20.luminrlibrary.authors.dtos.responses.AuthorResponse;
import com.github._Frederic20.luminrlibrary.authors.services.interfaces.AuthorService;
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
@RequestMapping("/api/authors")
@RequiredArgsConstructor
@Tag(name = "Authors", description = "Endpoints for authors management")
public class AuthorController {

    private final AuthorService authorService;

    @GetMapping
    @Operation(summary = "Get all authors (paginated)")
    public ResponseEntity<ApiResponse<PageResponseDTO<AuthorResponse>>> getAllAuthors(
            @ModelAttribute PageRequestDTO pageRequest
    ) {
        PageResponseDTO<AuthorResponse> response = authorService.getAllAuthors(pageRequest);
        return ResponseEntity.ok(ApiResponse.success(response, "Authors retrieved successfully."));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get author by ID")
    public ResponseEntity<ApiResponse<AuthorResponse>> getAuthorById(@PathVariable UUID id) {
        AuthorResponse response = authorService.getAuthorById(id);
        return ResponseEntity.ok(ApiResponse.success(response, "Author retrieved successfully."));
    }

    @PostMapping
    @Operation(summary = "Create a new author")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<ApiResponse<AuthorResponse>> createAuthor(@Valid @RequestBody AuthorRequest request) {
        AuthorResponse response = authorService.createAuthor(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Author created successfully."));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing author")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<ApiResponse<AuthorResponse>> updateAuthor(
            @PathVariable UUID id,
            @Valid @RequestBody AuthorRequest request
    ) {
        AuthorResponse response = authorService.updateAuthor(id, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Author updated successfully."));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Soft delete an author")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Void>> softDeleteAuthor(@PathVariable UUID id) {
        authorService.softDeleteAuthor(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Author deleted successfully."));
    }
}
