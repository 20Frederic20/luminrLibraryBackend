package com.github._Frederic20.luminrlibrary.auth.dtos.responses;

import com.github._Frederic20.luminrlibrary.users.dtos.responses.UserResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {
    private String accessToken;
    private String refreshToken;
    private UserResponse user;
    private List<String> roles;
}
