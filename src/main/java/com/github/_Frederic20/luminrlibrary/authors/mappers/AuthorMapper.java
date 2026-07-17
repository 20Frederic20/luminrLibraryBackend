package com.github._Frederic20.luminrlibrary.authors.mappers;

import com.github._Frederic20.luminrlibrary.authors.entities.Author;
import com.github._Frederic20.luminrlibrary.authors.dtos.requests.AuthorRequest;
import com.github._Frederic20.luminrlibrary.authors.dtos.responses.AuthorResponse;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = true))
public interface AuthorMapper {
    AuthorResponse toResponse(Author author);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    Author toEntity(AuthorRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    void updateEntity(AuthorRequest request, @MappingTarget Author author);
}
