package com.github._Frederic20.luminrlibrary.books.mappers;

import com.github._Frederic20.luminrlibrary.authors.mappers.AuthorMapper;
import com.github._Frederic20.luminrlibrary.books.entities.Book;
import com.github._Frederic20.luminrlibrary.books.dtos.requests.CreateBookRequest;
import com.github._Frederic20.luminrlibrary.books.dtos.requests.UpdateBookRequest;
import com.github._Frederic20.luminrlibrary.books.dtos.responses.BookResponse;
import com.github._Frederic20.luminrlibrary.categories.mappers.CategoryMapper;
import com.github._Frederic20.luminrlibrary.publishers.mappers.PublisherMapper;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", uses = {CategoryMapper.class, PublisherMapper.class, AuthorMapper.class}, builder = @Builder(disableBuilder = true))
public interface BookMapper {

    BookResponse toResponse(Book book);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "publisher", ignore = true)
    @Mapping(target = "authors", ignore = true)
    @Mapping(target = "availableQuantity", source = "quantity")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    Book toEntity(CreateBookRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "publisher", ignore = true)
    @Mapping(target = "authors", ignore = true)
    @Mapping(target = "availableQuantity", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    void updateEntity(UpdateBookRequest request, @MappingTarget Book book);
}
