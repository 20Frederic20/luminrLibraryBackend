package com.github._Frederic20.luminrlibrary.roles.services.interfaces;

import com.github._Frederic20.luminrlibrary.roles.dtos.requests.RoleRequest;
import com.github._Frederic20.luminrlibrary.roles.dtos.responses.RoleResponse;

import java.util.List;
import java.util.UUID;

public interface RoleService {
    List<RoleResponse> getAllRoles();
    RoleResponse getRoleById(UUID id);
    RoleResponse createRole(RoleRequest request);
    RoleResponse updateRole(UUID id, RoleRequest request);
    void deleteRole(UUID id);
}
