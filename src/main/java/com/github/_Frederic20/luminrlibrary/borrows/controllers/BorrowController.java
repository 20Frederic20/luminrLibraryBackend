package com.github._Frederic20.luminrlibrary.borrows.controllers;

import com.github._Frederic20.luminrlibrary.borrows.dtos.requests.BorrowBookRequest;
import com.github._Frederic20.luminrlibrary.borrows.dtos.responses.BorrowResponse;
import com.github._Frederic20.luminrlibrary.borrows.services.interfaces.BorrowService;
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

import java.security.Principal;
import java.util.UUID;

@RestController
@RequestMapping("/api/borrows")
@RequiredArgsConstructor
@Tag(name = "Borrows", description = "Endpoints for borrowing and returning books")
public class BorrowController {

    private final BorrowService borrowService;

    @PostMapping
    @Operation(summary = "Borrow a book for yourself, or on behalf of a member (ADMIN / MANAGER)")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<BorrowResponse>> borrowBook(
            Principal principal,
            @Valid @RequestBody BorrowBookRequest request
    ) {
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        BorrowResponse response = borrowService.borrowBook(principal.getName(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Book borrowed successfully."));
    }

    @PostMapping("/{id}/return")
    @Operation(summary = "Return a borrowed book")
    public ResponseEntity<ApiResponse<BorrowResponse>> returnBook(
            Principal principal,
            @PathVariable UUID id
    ) {
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        BorrowResponse response = borrowService.returnBook(principal.getName(), id);
        return ResponseEntity.ok(ApiResponse.success(response, "Book returned successfully."));
    }

    @GetMapping("/my")
    @Operation(summary = "Get current user's borrows (paginated)")
    public ResponseEntity<ApiResponse<PageResponseDTO<BorrowResponse>>> getMyBorrows(
            Principal principal,
            @ModelAttribute PageRequestDTO pageRequest
    ) {
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        PageResponseDTO<BorrowResponse> response = borrowService.getMyBorrows(principal.getName(), pageRequest);
        return ResponseEntity.ok(ApiResponse.success(response, "Your borrows retrieved successfully."));
    }

    @GetMapping
    @Operation(summary = "Get all borrows in the system (ADMIN only, paginated)")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PageResponseDTO<BorrowResponse>>> getAllBorrows(
            @ModelAttribute PageRequestDTO pageRequest
    ) {
        PageResponseDTO<BorrowResponse> response = borrowService.getAllBorrows(pageRequest);
        return ResponseEntity.ok(ApiResponse.success(response, "All borrows retrieved successfully."));
    }
}
