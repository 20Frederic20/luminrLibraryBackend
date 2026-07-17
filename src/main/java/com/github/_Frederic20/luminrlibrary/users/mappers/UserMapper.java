package com.github._Frederic20.luminrlibrary.users.mappers;

import com.github._Frederic20.luminrlibrary.roles.entities.Role;
import com.github._Frederic20.luminrlibrary.users.entities.User;
import com.github._Frederic20.luminrlibrary.users.dtos.responses.UserResponse;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = true))
public interface UserMapper {

    @Mapping(target = "roles", expression = "java(mapRoles(user.getRoles()))")
    @Mapping(target = "active", source = "active")
    UserResponse toResponse(User user);

    default List<String> mapRoles(Set<Role> roles) {
        if (roles == null) {
            return Collections.emptyList();
        }
        return roles.stream()
                .map(Role::getName)
                .collect(Collectors.toList());
    }
}
