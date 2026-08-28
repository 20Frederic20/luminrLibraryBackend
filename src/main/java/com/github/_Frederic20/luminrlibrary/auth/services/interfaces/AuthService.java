package com.github._Frederic20.luminrlibrary.auth.services.interfaces;

import com.github._Frederic20.luminrlibrary.auth.dtos.requests.*;
import com.github._Frederic20.luminrlibrary.auth.dtos.responses.*;
import com.github._Frederic20.luminrlibrary.users.dtos.responses.UserResponse;

public interface AuthService {
    UserResponse register(RegisterRequest request);
    LoginResponse login(LoginRequest request);
    RefreshTokenResponse refreshToken(RefreshTokenRequest request);
    void logout(String refreshTokenStr);
    ForgotPasswordResponse forgotPassword(ForgotPasswordRequest request);
    void resetPassword(ResetPasswordRequest request);
    void changePassword(String currentEmail, ChangePasswordRequest request);
    UserResponse getCurrentUserProfile(String currentEmail);
}
