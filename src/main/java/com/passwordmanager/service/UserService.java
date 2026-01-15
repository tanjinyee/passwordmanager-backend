package com.passwordmanager.service;

import com.passwordmanager.dto.LoginRequest;
import com.passwordmanager.dto.RegisterRequest;
import com.passwordmanager.model.User;

public interface UserService {
// 1. Sign Up
    User registerUser(RegisterRequest request);

    // 2. Login
    User authenticateUser(LoginRequest request);
}
