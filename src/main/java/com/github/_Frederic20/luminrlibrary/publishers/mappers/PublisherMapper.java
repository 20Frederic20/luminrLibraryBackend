package com.github._Frederic20.luminrlibrary.publishers.mappers;

import com.github._Frederic20.luminrlibrary.publishers.entities.Publisher;
import com.github._Frederic20.luminrlibrary.publishers.dtos.requests.PublisherRequest;
import com.github._Frederic20.luminrlibrary.publishers.dtos.responses.PublisherResponse;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = true))
public interface PublisherMapper {
    PublisherResponse toResponse(Publisher publisher);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    Publisher toEntity(PublisherRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    void updateEntity(PublisherRequest request, @MappingTarget Publisher publisher);
}
