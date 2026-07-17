package com.github._Frederic20.luminrlibrary.users.services.interfaces;

import com.github._Frederic20.luminrlibrary.common.pagination.PageRequestDTO;
import com.github._Frederic20.luminrlibrary.common.pagination.PageResponseDTO;
import com.github._Frederic20.luminrlibrary.users.dtos.requests.CreateUserRequest;
import com.github._Frederic20.luminrlibrary.users.dtos.requests.UpdateUserRequest;
import com.github._Frederic20.luminrlibrary.users.dtos.responses.UserResponse;

import java.util.Set;
import java.util.UUID;

public interface UserService {
    PageResponseDTO<UserResponse> getAllUsers(PageRequestDTO pageRequest);
    UserResponse getUserById(UUID id);
    UserResponse createUser(CreateUserRequest request);
    UserResponse updateUser(UUID id, UpdateUserRequest request);
    void softDeleteUser(UUID id);
    UserResponse activateUser(UUID id);
    UserResponse deactivateUser(UUID id);
    UserResponse assignRoles(UUID id, Set<String> roles);
}
