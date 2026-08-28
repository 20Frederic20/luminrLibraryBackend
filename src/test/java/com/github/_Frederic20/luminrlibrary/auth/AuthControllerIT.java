package com.github._Frederic20.luminrlibrary.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github._Frederic20.luminrlibrary.IntegrationTestHelper;
import com.github._Frederic20.luminrlibrary.auth.dtos.requests.*;
import com.github._Frederic20.luminrlibrary.auth.dtos.responses.ForgotPasswordResponse;
import com.github._Frederic20.luminrlibrary.auth.dtos.responses.LoginResponse;
import com.github._Frederic20.luminrlibrary.auth.dtos.responses.RefreshTokenResponse;
import com.github._Frederic20.luminrlibrary.common.responses.ApiResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private IntegrationTestHelper testHelper;

    @BeforeEach
    void setUp() {
        testHelper.cleanDatabase();
    }

    @Test
    void testRegisterLoginAndFlows() throws Exception {
        // 1. Register
        RegisterRequest registerReq = RegisterRequest.builder()
                .firstName("Alice")
                .lastName("Smith")
                .email("alice@example.com")
                .password("Password123!") // Valid password
                .build();

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerReq)))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.email").value("alice@example.com"));

        // 2. Login
        LoginRequest loginReq = LoginRequest.builder()
                .email("alice@example.com")
                .password("Password123!")
                .build();

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginReq)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.data.refreshToken").isNotEmpty())
                .andReturn();

        String body = loginResult.getResponse().getContentAsString();
        ApiResponse<?> apiResponse = objectMapper.readValue(body, ApiResponse.class);
        LoginResponse loginResponse = objectMapper.convertValue(apiResponse.getData(), LoginResponse.class);
        String accessToken = loginResponse.getAccessToken();
        String refreshToken = loginResponse.getRefreshToken();

        // 3. Get Me
        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + accessToken))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.email").value("alice@example.com"));

        // 4. Refresh Token
        RefreshTokenRequest refreshReq = RefreshTokenRequest.builder()
                .refreshToken(refreshToken)
                .build();

        MvcResult refreshResult = mockMvc.perform(post("/api/auth/refresh-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(refreshReq)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                .andReturn();

        ApiResponse<?> refreshApiResponse = objectMapper.readValue(refreshResult.getResponse().getContentAsString(), ApiResponse.class);
        RefreshTokenResponse refreshResponse = objectMapper.convertValue(refreshApiResponse.getData(), RefreshTokenResponse.class);
        String newAccessToken = refreshResponse.getAccessToken();
        assertThat(newAccessToken).isNotEmpty();

        // 5. Change Password
        ChangePasswordRequest changeReq = ChangePasswordRequest.builder()
                .oldPassword("Password123!")
                .newPassword("NewPassword456$")
                .confirmPassword("NewPassword456$")
                .build();

        mockMvc.perform(put("/api/auth/change-password")
                        .header("Authorization", "Bearer " + newAccessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(changeReq)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        // 6. Login with old password should fail, and login with new should succeed
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginReq)))
                .andDo(print())
                .andExpect(status().isUnauthorized());

        loginReq.setPassword("NewPassword456$");
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginReq)))
                .andDo(print())
                .andExpect(status().isOk());
    }

    @Test
    void testDeactivatedUserCannotLogin() throws Exception {
        // Create user
        testHelper.createTestUser("deactivated@example.com", "Password123!", "USER", false);

        LoginRequest loginReq = LoginRequest.builder()
                .email("deactivated@example.com")
                .password("Password123!")
                .build();

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginReq)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testForgotPasswordAndResetPassword() throws Exception {
        // Create user
        testHelper.createTestUser("reset@example.com", "Password123!", "USER", true);

        ForgotPasswordRequest forgotReq = ForgotPasswordRequest.builder()
                .email("reset@example.com")
                .build();

        MvcResult forgotResult = mockMvc.perform(post("/api/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(forgotReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.token").isNotEmpty())
                .andReturn();

        ApiResponse<?> forgotResponse = objectMapper.readValue(forgotResult.getResponse().getContentAsString(), ApiResponse.class);
        ForgotPasswordResponse fpData = objectMapper.convertValue(forgotResponse.getData(), ForgotPasswordResponse.class);
        String resetToken = fpData.getToken();

        // Reset password
        ResetPasswordRequest resetReq = ResetPasswordRequest.builder()
                .resetToken(resetToken)
                .newPassword("ResetPassword123!")
                .confirmPassword("ResetPassword123!")
                .build();

        mockMvc.perform(post("/api/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(resetReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        // Attempt login with new password
        LoginRequest loginReq = LoginRequest.builder()
                .email("reset@example.com")
                .password("ResetPassword123!")
                .build();

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginReq)))
                .andExpect(status().isOk());
    }
}
