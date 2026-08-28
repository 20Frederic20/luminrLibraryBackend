package com.github._Frederic20.luminrlibrary.publishers.controllers;

import com.github._Frederic20.luminrlibrary.common.pagination.PageRequestDTO;
import com.github._Frederic20.luminrlibrary.common.pagination.PageResponseDTO;
import com.github._Frederic20.luminrlibrary.common.responses.ApiResponse;
import com.github._Frederic20.luminrlibrary.publishers.dtos.requests.PublisherRequest;
import com.github._Frederic20.luminrlibrary.publishers.dtos.responses.PublisherResponse;
import com.github._Frederic20.luminrlibrary.publishers.services.interfaces.PublisherService;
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
@RequestMapping("/api/publishers")
@RequiredArgsConstructor
@Tag(name = "Publishers", description = "Endpoints for publishers management")
public class PublisherController {

    private final PublisherService publisherService;

    @GetMapping
    @Operation(summary = "Get all publishers (paginated)")
    public ResponseEntity<ApiResponse<PageResponseDTO<PublisherResponse>>> getAllPublishers(
            @ModelAttribute PageRequestDTO pageRequest
    ) {
        PageResponseDTO<PublisherResponse> response = publisherService.getAllPublishers(pageRequest);
        return ResponseEntity.ok(ApiResponse.success(response, "Publishers retrieved successfully."));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get publisher by ID")
    public ResponseEntity<ApiResponse<PublisherResponse>> getPublisherById(@PathVariable UUID id) {
        PublisherResponse response = publisherService.getPublisherById(id);
        return ResponseEntity.ok(ApiResponse.success(response, "Publisher retrieved successfully."));
    }

    @PostMapping
    @Operation(summary = "Create a new publisher")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<ApiResponse<PublisherResponse>> createPublisher(@Valid @RequestBody PublisherRequest request) {
        PublisherResponse response = publisherService.createPublisher(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Publisher created successfully."));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing publisher")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<ApiResponse<PublisherResponse>> updatePublisher(
            @PathVariable UUID id,
            @Valid @RequestBody PublisherRequest request
    ) {
        PublisherResponse response = publisherService.updatePublisher(id, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Publisher updated successfully."));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Soft delete a publisher")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Void>> softDeletePublisher(@PathVariable UUID id) {
        publisherService.softDeletePublisher(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Publisher deleted successfully."));
    }
}
