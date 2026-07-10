package com.storage.management.service;

import com.storage.management.dto.auth.LoginRequest;
import com.storage.management.dto.auth.LoginResponse;

public interface AuthService {

    LoginResponse login(LoginRequest request);

}