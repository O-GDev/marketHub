package africa.estore.markethub.service;

import africa.estore.markethub.dto.request.*;
import africa.estore.markethub.dto.response.AuthResponse;
import africa.estore.markethub.dto.response.MessageResponse;
import africa.estore.markethub.dto.response.UserResponse;

public interface AuthService {
    UserResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    AuthResponse refresh(RefreshTokenRequest request);
    void logout(RefreshTokenRequest request);
    void logoutAll();
    MessageResponse forgotPassword(ForgotPasswordRequest request);
    MessageResponse resetPassword(ResetPasswordRequest request);
    MessageResponse verifyEmail(VerifyEmailRequest request);
    MessageResponse requestEmailVerification(ForgotPasswordRequest request);
}
