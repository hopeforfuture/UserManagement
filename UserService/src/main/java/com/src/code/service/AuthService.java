
package com.src.code.service;

import com.src.code.dto.LoginRequest;
import com.src.code.dto.LoginResponse;

public interface AuthService {

    LoginResponse login(LoginRequest request);

    void logout(String token);
}
