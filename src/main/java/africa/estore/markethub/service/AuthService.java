package africa.estore.markethub.service;

import africa.estore.markethub.dto.request.LoginRequest;
import africa.estore.markethub.dto.request.RefreshTokenRequest;
import africa.estore.markethub.dto.request.RegisterRequest;
import africa.estore.markethub.dto.response.AuthResponse;
import africa.estore.markethub.dto.response.UserResponse;

public interface AuthService {
    UserResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    AuthResponse refresh(RefreshTokenRequest request);
    void logout(RefreshTokenRequest request);
}
