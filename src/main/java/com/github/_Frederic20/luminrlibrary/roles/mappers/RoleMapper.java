package com.github._Frederic20.luminrlibrary.roles.mappers;

import com.github._Frederic20.luminrlibrary.roles.entities.Role;
import com.github._Frederic20.luminrlibrary.roles.dtos.requests.RoleRequest;
import com.github._Frederic20.luminrlibrary.roles.dtos.responses.RoleResponse;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = true))
public interface RoleMapper {
    RoleResponse toResponse(Role role);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    Role toEntity(RoleRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    void updateEntity(RoleRequest request, @MappingTarget Role role);
}
