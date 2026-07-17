package com.github._Frederic20.luminrlibrary.categories.mappers;

import com.github._Frederic20.luminrlibrary.categories.entities.Category;
import com.github._Frederic20.luminrlibrary.categories.dtos.requests.CategoryRequest;
import com.github._Frederic20.luminrlibrary.categories.dtos.responses.CategoryResponse;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = true))
public interface CategoryMapper {
    CategoryResponse toResponse(Category category);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    Category toEntity(CategoryRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    void updateEntity(CategoryRequest request, @MappingTarget Category category);
}
