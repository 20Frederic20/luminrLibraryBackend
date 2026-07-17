package com.github._Frederic20.luminrlibrary.categories.services.interfaces;

import com.github._Frederic20.luminrlibrary.categories.dtos.requests.CategoryRequest;
import com.github._Frederic20.luminrlibrary.categories.dtos.responses.CategoryResponse;
import com.github._Frederic20.luminrlibrary.common.pagination.PageRequestDTO;
import com.github._Frederic20.luminrlibrary.common.pagination.PageResponseDTO;

import java.util.UUID;

public interface CategoryService {
    PageResponseDTO<CategoryResponse> getAllCategories(PageRequestDTO pageRequest);
    CategoryResponse getCategoryById(UUID id);
    CategoryResponse createCategory(CategoryRequest request);
    CategoryResponse updateCategory(UUID id, CategoryRequest request);
    void softDeleteCategory(UUID id);
}
