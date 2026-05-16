package com.example.sirh.auth.service;

import com.example.sirh.auth.dto.AuthResponse;
import com.example.sirh.auth.dto.LoginRequest;
import com.example.sirh.auth.dto.RefreshTokenRequest;
import com.example.sirh.auth.dto.RegisterRequest;
import com.example.sirh.auth.entity.User;
import jakarta.servlet.http.HttpServletRequest;

public interface IAuthService {

    AuthResponse login(LoginRequest request, HttpServletRequest httpRequest);

    User register(RegisterRequest request);

    User getCurrentUser(String username);

    void changePassword(String username, String currentPassword, String newPassword, HttpServletRequest httpRequest);

    AuthResponse refreshToken(RefreshTokenRequest request, HttpServletRequest httpRequest);

    void logout(String username, HttpServletRequest httpRequest);
}
