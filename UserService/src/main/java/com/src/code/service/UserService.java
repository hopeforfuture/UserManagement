
package com.src.code.service;

import org.springframework.web.multipart.MultipartFile;

import com.src.code.dto.UserRequest;
import com.src.code.dto.UserResponse;

public interface UserService {

    UserResponse createUser(
            UserRequest request,
            MultipartFile avatar
    );

    void verifyEmail(String token);
}
