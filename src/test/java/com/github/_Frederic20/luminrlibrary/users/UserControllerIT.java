package com.github._Frederic20.luminrlibrary.users;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github._Frederic20.luminrlibrary.IntegrationTestHelper;
import com.github._Frederic20.luminrlibrary.auth.dtos.requests.LoginRequest;
import com.github._Frederic20.luminrlibrary.auth.dtos.responses.LoginResponse;
import com.github._Frederic20.luminrlibrary.common.responses.ApiResponse;
import com.github._Frederic20.luminrlibrary.users.dtos.requests.CreateUserRequest;
import com.github._Frederic20.luminrlibrary.users.dtos.requests.UpdateUserRequest;
import com.github._Frederic20.luminrlibrary.users.entities.User;
import com.github._Frederic20.luminrlibrary.users.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Collections;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class UserControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private IntegrationTestHelper testHelper;

    @Autowired
    private UserRepository userRepository;

    private String adminToken;
    private String userToken;

    @BeforeEach
    void setUp() throws Exception {
        testHelper.cleanDatabase();

        // Create ADMIN, USER, and MANAGER roles
        testHelper.createTestUser("admin@example.com", "Password123!", "ADMIN", true);
        testHelper.createTestUser("user@example.com", "Password123!", "USER", true);
        testHelper.createRoleIfNotExist("MANAGER", "Manager role");

        // Get tokens
        adminToken = obtainAccessToken("admin@example.com", "Password123!");
        userToken = obtainAccessToken("user@example.com", "Password123!");
    }

    private String obtainAccessToken(String email, String password) throws Exception {
        LoginRequest req = LoginRequest.builder().email(email).password(password).build();
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andReturn();

        ApiResponse<?> apiResponse = objectMapper.readValue(result.getResponse().getContentAsString(), ApiResponse.class);
        LoginResponse lr = objectMapper.convertValue(apiResponse.getData(), LoginResponse.class);
        return lr.getAccessToken();
    }

    @Test
    void testUserCrudAsAdmin() throws Exception {
        // 1. Create User
        CreateUserRequest createReq = CreateUserRequest.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john@example.com")
                .password("Password123!")
                .roles(Collections.singleton("USER"))
                .isActive(true)
                .build();

        MvcResult createResult = mockMvc.perform(post("/api/users")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.email").value("john@example.com"))
                .andReturn();

        ApiResponse<?> apiResponse = objectMapper.readValue(createResult.getResponse().getContentAsString(), ApiResponse.class);
        LinkedHashMapWrapper wrapper = objectMapper.convertValue(apiResponse.getData(), LinkedHashMapWrapper.class);
        UUID userId = UUID.fromString(wrapper.getId());

        // 2. Get User
        mockMvc.perform(get("/api/users/" + userId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.firstName").value("John"));

        // 3. Update User
        UpdateUserRequest updateReq = UpdateUserRequest.builder()
                .firstName("Johnny")
                .lastName("Doe")
                .email("john@example.com")
                .roles(Collections.singleton("MANAGER"))
                .isActive(true)
                .build();

        mockMvc.perform(put("/api/users/" + userId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.firstName").value("Johnny"))
                .andExpect(jsonPath("$.data.roles[0]").value("MANAGER"));

        // 4. Deactivate User
        mockMvc.perform(put("/api/users/" + userId + "/deactivate")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.active").value(false));

        // 5. Activate User
        mockMvc.perform(put("/api/users/" + userId + "/activate")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.active").value(true));

        // 6. Soft Delete User
        mockMvc.perform(delete("/api/users/" + userId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        // 7. Get user after soft delete should fail with 404 because @SQLRestriction excludes soft deleted records
        mockMvc.perform(get("/api/users/" + userId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void testUserCrudAccessDeniedForNonAdmin() throws Exception {
        mockMvc.perform(get("/api/users")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class LinkedHashMapWrapper {
        private String id;
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
    }
}
