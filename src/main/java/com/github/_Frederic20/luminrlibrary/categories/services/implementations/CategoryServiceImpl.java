package com.github._Frederic20.luminrlibrary.categories.services.implementations;

import com.github._Frederic20.luminrlibrary.categories.dtos.requests.CategoryRequest;
import com.github._Frederic20.luminrlibrary.categories.dtos.responses.CategoryResponse;
import com.github._Frederic20.luminrlibrary.categories.entities.Category;
import com.github._Frederic20.luminrlibrary.categories.mappers.CategoryMapper;
import com.github._Frederic20.luminrlibrary.categories.repositories.CategoryRepository;
import com.github._Frederic20.luminrlibrary.categories.services.interfaces.CategoryService;
import com.github._Frederic20.luminrlibrary.common.exceptions.ResourceNotFoundException;
import com.github._Frederic20.luminrlibrary.common.pagination.PageRequestDTO;
import com.github._Frederic20.luminrlibrary.common.pagination.PageResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<CategoryResponse> getAllCategories(PageRequestDTO pageRequest) {
        Pageable pageable = pageRequest.toPageable();
        Page<Category> categoriesPage = categoryRepository.findAll(pageable);
        List<CategoryResponse> list = categoriesPage.getContent().stream()
                .map(categoryMapper::toResponse)
                .collect(Collectors.toList());
        return PageResponseDTO.of(categoriesPage, list);
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryResponse getCategoryById(UUID id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + id));
        return categoryMapper.toResponse(category);
    }

    @Override
    @Transactional
    public CategoryResponse createCategory(CategoryRequest request) {
        Category category = categoryMapper.toEntity(request);
        Category saved = categoryRepository.save(category);
        return categoryMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public CategoryResponse updateCategory(UUID id, CategoryRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + id));
        categoryMapper.updateEntity(request, category);
        Category saved = categoryRepository.save(category);
        return categoryMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void softDeleteCategory(UUID id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + id));
        category.setDeletedAt(LocalDateTime.now());
        categoryRepository.save(category);
    }
}
