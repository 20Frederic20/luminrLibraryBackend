package com.github._Frederic20.luminrlibrary.categories.controllers;

import com.github._Frederic20.luminrlibrary.categories.dtos.requests.CategoryRequest;
import com.github._Frederic20.luminrlibrary.categories.dtos.responses.CategoryResponse;
import com.github._Frederic20.luminrlibrary.categories.services.interfaces.CategoryService;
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
@RequestMapping("/api/categories")
@RequiredArgsConstructor
@Tag(name = "Categories", description = "Endpoints for categories management")
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping
    @Operation(summary = "Get all categories (paginated)")
    public ResponseEntity<ApiResponse<PageResponseDTO<CategoryResponse>>> getAllCategories(
            @ModelAttribute PageRequestDTO pageRequest
    ) {
        PageResponseDTO<CategoryResponse> response = categoryService.getAllCategories(pageRequest);
        return ResponseEntity.ok(ApiResponse.success(response, "Categories retrieved successfully."));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get category by ID")
    public ResponseEntity<ApiResponse<CategoryResponse>> getCategoryById(@PathVariable UUID id) {
        CategoryResponse response = categoryService.getCategoryById(id);
        return ResponseEntity.ok(ApiResponse.success(response, "Category retrieved successfully."));
    }

    @PostMapping
    @Operation(summary = "Create a new category")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<ApiResponse<CategoryResponse>> createCategory(@Valid @RequestBody CategoryRequest request) {
        CategoryResponse response = categoryService.createCategory(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Category created successfully."));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing category")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<ApiResponse<CategoryResponse>> updateCategory(
            @PathVariable UUID id,
            @Valid @RequestBody CategoryRequest request
    ) {
        CategoryResponse response = categoryService.updateCategory(id, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Category updated successfully."));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Soft delete a category")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Void>> softDeleteCategory(@PathVariable UUID id) {
        categoryService.softDeleteCategory(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Category deleted successfully."));
    }
}
