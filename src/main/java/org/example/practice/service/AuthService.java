package org.example.practice.service;

import org.example.practice.DTO.AuthResponse;
import org.example.practice.DTO.LoginRequest;
import org.example.practice.DTO.RegisterRequest;

public interface AuthService {

    AuthResponse registerUser(RegisterRequest request);

    AuthResponse loginUser(LoginRequest request);

}
